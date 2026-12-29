
package com.bernardomg.security.adapter.outbound.mail.test.password.reset.usecase.service.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

import java.util.Locale;
import java.util.Properties;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.i18n.LocaleContext;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import com.bernardomg.security.adapter.outbound.mail.password.reset.usecase.service.SpringMailPasswordNotificationService;
import com.bernardomg.security.domain.user.model.NotificationRecipient;
import com.bernardomg.security.domain.user.model.User;
import com.bernardomg.security.usecase.password.reset.service.PasswordNotificationService;

import jakarta.mail.Address;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

@ExtendWith(MockitoExtension.class)
@DisplayName("SpringMailPasswordNotificationService - sendPasswordRecoveryMessage")
class TestSpringMailPasswordNotificationServiceTemplate {

    @Mock
    private JavaMailSender              javaMailSender;

    private PasswordNotificationService passwordNotificationService;

    private LocaleContext               previousLocaleContext;

    private String htmlBody(final Part part) throws Exception {
        final Multipart multipart;

        if (part.isMimeType("text/html")) {
            return (String) part.getContent();
        }

        if (part.isMimeType("multipart/*")) {
            multipart = (Multipart) part.getContent();
            for (int i = 0; i < multipart.getCount(); i++) {
                final String html;

                html = htmlBody(multipart.getBodyPart(i));
                if (!html.isEmpty()) {
                    return html;
                }
            }
        }

        return "";
    }

    @BeforeEach
    void initializeService() {
        final ClassLoaderTemplateResolver resolver;
        final SpringTemplateEngine        templateEngine;
        final ResourceBundleMessageSource messageSource;

        previousLocaleContext = LocaleContextHolder.getLocaleContext();

        resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");
        resolver.setCacheable(false);

        messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("security-messages/messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setFallbackToSystemLocale(false);
        messageSource.setUseCodeAsDefaultMessage(false);

        templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(resolver);
        templateEngine.setTemplateEngineMessageSource(messageSource);

        passwordNotificationService = new SpringMailPasswordNotificationService(templateEngine, javaMailSender,
            "sender@example.com", "https://example.com/password-reset", "Example App", messageSource);
    }

    @AfterEach
    void restoreLocale() {
        LocaleContextHolder.setLocaleContext(previousLocaleContext);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = { "en-GB", "es-ES" })
    @DisplayName("When sending a password notification, then the production template and messages are rendered")
    void testSendPasswordRecoveryMessage_TemplateAndMessagesRendered(final String languageTag) throws Exception {
        final User                    user;
        final String                  token;
        final MimeMessage             message;
        final MimeMessagePreparator[] preparators;
        final Address[]               senders;
        final Address[]               recipients;
        final String                  subject;
        final String                  html;

        // GIVEN
        LocaleContextHolder.setLocale(Locale.forLanguageTag(languageTag));

        user = User.newUser("alice", "alice@example.com", "Alice");
        token = "integration-test-token";
        message = new MimeMessage(Session.getInstance(new Properties()));
        preparators = new MimeMessagePreparator[1];

        doAnswer(invocation -> {
            preparators[0] = invocation.getArgument(0);
            return null;
        }).when(javaMailSender)
            .send(any(MimeMessagePreparator.class));

        // WHEN
        passwordNotificationService.sendPasswordRecoveryMessage(NotificationRecipient.from(user), token);

        // THEN
        assertThat(preparators[0])
            .as("The email preparator is generated")
            .isNotNull();

        preparators[0].prepare(message);
        message.saveChanges();

        senders = message.getFrom();
        recipients = message.getAllRecipients();
        subject = message.getSubject();
        html = htmlBody(message);

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(senders)
                .as("The email sender")
                .extracting(Object::toString)
                .singleElement()
                .isEqualTo("sender@example.com");
            softly.assertThat(recipients)
                .as("The email recipient")
                .extracting(Object::toString)
                .singleElement()
                .isEqualTo(user.email());
            softly.assertThat(subject)
                .as("The resolved email subject")
                .isNotBlank()
                .contains("Example App")
                .doesNotContain("email.password.reset.title", "{0}", "??");
            softly.assertThat(html)
                .as("The rendered HTML with resolved messages")
                .isNotBlank()
                .contains("https://example.com/password-reset/" + token)
                .doesNotContain("${url}", "??");
        });
    }

}

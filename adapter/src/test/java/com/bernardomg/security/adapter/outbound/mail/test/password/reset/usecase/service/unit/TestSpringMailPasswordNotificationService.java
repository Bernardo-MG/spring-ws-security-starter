
package com.bernardomg.security.adapter.outbound.mail.test.password.reset.usecase.service.unit;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.thymeleaf.spring6.SpringTemplateEngine;

import com.bernardomg.security.adapter.outbound.mail.password.reset.usecase.service.SpringMailPasswordNotificationService;
import com.bernardomg.security.adapter.test.config.jwt.factory.Tokens;
import com.bernardomg.security.adapter.test.config.user.factory.Users;
import com.bernardomg.security.domain.user.model.NotificationRecipient;
import com.bernardomg.security.usecase.password.reset.service.PasswordNotificationService;

@ExtendWith(MockitoExtension.class)
@DisplayName("SpringMailPasswordNotificationService - sendPasswordRecoveryMessage")
class TestSpringMailPasswordNotificationService {

    @Mock
    private JavaMailSender              javaMailSender;

    @Mock
    private MessageSource               messageSource;

    private PasswordNotificationService passwordNotificationService;

    @Mock
    private SpringTemplateEngine        templateEng;

    @BeforeEach
    final void initializeSender() {
        passwordNotificationService = new SpringMailPasswordNotificationService(templateEng, javaMailSender,
            "sender@somewhere.com", "http://somewhere.com", "App", messageSource);
    }

    @Test
    @DisplayName("When sending a password notification, then the message is sent to the target email")
    void testSendEmail_Content() throws Exception {
        // WHEN
        passwordNotificationService.sendPasswordRecoveryMessage(NotificationRecipient.from(Users.enabled()),
            Tokens.TOKEN);

        // THEN
        verify(javaMailSender).send(ArgumentMatchers.any(MimeMessagePreparator.class));
    }

}

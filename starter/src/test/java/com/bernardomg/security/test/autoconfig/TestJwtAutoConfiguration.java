
package com.bernardomg.security.test.autoconfig;

import static org.assertj.core.api.Assertions.assertThat;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import com.bernardomg.jwt.encoding.TokenDecoder;
import com.bernardomg.jwt.encoding.TokenEncoder;
import com.bernardomg.security.configuration.JwtAutoConfiguration;
import com.bernardomg.security.test.config.factory.JwtConstants;

@DisplayName("JwtAutoConfiguration - configure")
final class TestJwtAutoConfiguration {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(JwtAutoConfiguration.class));

    @Test
    @DisplayName("When auto-configuration uses default settings, then the default beans are created")
    void test_DefaultBeans() {
        // GIVEN
        contextRunner.withPropertyValues("security.jwt.secret=" + JwtConstants.SECRET)
            // WHEN
            .run(context -> {
                // THEN
                assertThat(context.getStartupFailure()).as(
                    "When auto-configuration uses default settings, then the default beans are created (context get startup failure)")
                    .isNull();
                assertThat(context.getBeansOfType(SecretKey.class)).as("SecretKey beans")
                    .containsOnlyKeys("jwtSecretKey");

                assertThat(context.getBeansOfType(TokenDecoder.class)).as("TokenDecoder beans")
                    .containsOnlyKeys("jwtTokenDecoder");

                assertThat(context.getBeansOfType(TokenEncoder.class)).as("TokenEncoder beans")
                    .containsOnlyKeys("jwtTokenEncoder");
            });
    }

    @Test
    @DisplayName("When the secret is missing, then application startup fails")
    void test_SecretIsMissing() {
        // WHEN
        contextRunner.run(context -> {
            // THEN
            assertThat(context.getStartupFailure()).as("The startup failure identifies the missing JWT secret")
                .hasMessageContaining("security.jwt");
        });
    }

    @Test
    @DisplayName("When the secret is too short, then application startup fails")
    void test_SecretIsTooShort() {
        // GIVEN
        contextRunner.withPropertyValues("security.jwt.secret=" + JwtConstants.SECRET)
            .withPropertyValues("security.jwt.secret=short")
            // WHEN
            .run(context -> {
                // THEN
                assertThat(context.getStartupFailure()).as("startup failure")
                    .isNotNull();
            });
    }

}


package com.bernardomg.security.test.autoconfig;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import com.bernardomg.security.configuration.JwtProperties;
import com.bernardomg.security.test.config.factory.JwtConstants;

@DisplayName("JwtProperties - bind properties")
final class TestJwtProperties {

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(JwtProperties.class)
    static class JwtPropertiesConfiguration {}

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(JwtPropertiesConfiguration.class))
        .withPropertyValues("security.jwt.secret=" + JwtConstants.SECRET);

    @Test
    @DisplayName("When properties are provided, then they are bound")
    void testProperties_BindsJwtProperties() {
        final ApplicationContextRunner configuredRunner;

        // GIVEN
        configuredRunner = contextRunner.withPropertyValues("security.jwt.validity=30m");

        // WHEN
        configuredRunner.run(context -> {
            // THEN
            assertThat(context.getBean(JwtProperties.class)).as("The bound JWT configuration")
                .isEqualTo(new JwtProperties(JwtConstants.SECRET, Duration.ofMinutes(30)));
        });
    }

    @Test
    @DisplayName("When validity is missing, then the default value is used")
    void testProperties_UsesDefaultValidity() {
        // WHEN
        contextRunner.run(context -> {
            // THEN
            assertThat(context.getBean(JwtProperties.class)).as("The bound JWT configuration")
                .isEqualTo(new JwtProperties(JwtConstants.SECRET, Duration.ofHours(1)));
        });
    }

}

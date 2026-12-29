
package com.bernardomg.security.test.autoconfig;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import com.bernardomg.security.configuration.CorsProperties;

@DisplayName("CorsProperties - bind properties")
final class TestCorsProperties {

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(CorsProperties.class)
    static class CorsPropertiesConfiguration {}

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
        .withUserConfiguration(CorsPropertiesConfiguration.class);

    @Test
    @DisplayName("When no properties are provided, then the defaults are applied")
    void testProperties_AppliesDefaults() {
        // WHEN
        contextRunner.run(context -> {
            // THEN
            assertThat(context.getBean(CorsProperties.class)).as("The bound CORS configuration")
                .isEqualTo(new CorsProperties("/**", List.of("Authorization", "Content-Type"), List.of("GET"),
                    List.of(), List.of()));
        });
    }

    @Test
    @DisplayName("When properties are provided, then they are bound")
    void testProperties_BindsConfiguredValues() {
        final ApplicationContextRunner configuredRunner;

        // GIVEN
        configuredRunner = contextRunner.withPropertyValues("security.cors.pattern=/api/**",
            "security.cors.allowed-origins=https://example.com", "security.cors.allowed-methods=GET,POST",
            "security.cors.allowed-headers=Authorization,Content-Type,X-Test",
            "security.cors.exposed-headers=X-Request-Id");

        // WHEN
        configuredRunner.run(context -> {
            // THEN
            assertThat(context.getBean(CorsProperties.class)).as("The bound CORS configuration")
                .isEqualTo(new CorsProperties("/api/**", List.of("Authorization", "Content-Type", "X-Test"),
                    List.of("GET", "POST"), List.of("https://example.com"), List.of("X-Request-Id")));
        });
    }

}

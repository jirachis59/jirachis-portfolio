
package com.jirachis.portfolio.security;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductionSecurityProfileTest {

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner()
                    .withUserConfiguration(TestConfiguration.class);

    @Test
    void validatorIsNotLoadedWithoutProductionProfile() {
        contextRunner.run(context -> {
            assertNull(context.getStartupFailure());

            assertTrue(
                    context.getBeansOfType(
                            ProductionSecurityConfigurationValidator.class
                    ).isEmpty()
            );
        });
    }

    @Test
    void validatorLoadsWithValidProductionConfiguration() {
        contextRunner
                .withInitializer(context ->
                        context.getEnvironment().setActiveProfiles("prod")
                )
                .withPropertyValues(
                        "app.cookie.secure=true",
                        "app.cookie.same-site=Lax",
                        "app.cors.allowed-origins=https://portfolio.example.com"
                )
                .run(context -> {
                    assertNull(context.getStartupFailure());

                    ProductionSecurityConfigurationValidator validator =
                            context.getBean(
                                    ProductionSecurityConfigurationValidator.class
                            );

                    assertNotNull(validator);
                });
    }

    @Test
    void invalidProductionConfigurationPreventsStartup() {
        contextRunner
                .withInitializer(context ->
                        context.getEnvironment().setActiveProfiles("prod")
                )
                .withPropertyValues(
                        "app.cookie.secure=false",
                        "app.cookie.same-site=Lax",
                        "app.cors.allowed-origins=https://portfolio.example.com"
                )
                .run(context -> {
                    assertNotNull(context.getStartupFailure());
                });
    }

    @Test
    void productionProfileDisablesApiDocumentation() {
        contextRunner
                .withInitializer(context ->
                        context.getEnvironment().setActiveProfiles("prod")
                )
                .withInitializer(
                        new ConfigDataApplicationContextInitializer()
                )
                .withPropertyValues(
                        "app.cookie.secure=true",
                        "app.cookie.same-site=Lax",
                        "app.cors.allowed-origins=https://portfolio.example.com"
                )
                .run(context -> {
                    assertNull(context.getStartupFailure());

                    assertEquals(
                            Boolean.FALSE,
                            context.getEnvironment().getProperty(
                                    "springdoc.api-docs.enabled",
                                    Boolean.class
                            )
                    );

                    assertEquals(
                            Boolean.FALSE,
                            context.getEnvironment().getProperty(
                                    "springdoc.swagger-ui.enabled",
                                    Boolean.class
                            )
                    );
                });
    }

    @Configuration(proxyBeanMethods = false)
    @Import(ProductionSecurityConfigurationValidator.class)
    static class TestConfiguration {

        @Bean
        static PropertySourcesPlaceholderConfigurer
                propertySourcesPlaceholderConfigurer() {
            return new PropertySourcesPlaceholderConfigurer();
        }
    }
}

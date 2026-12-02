package com.example.cadastro.config;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminCredentialsTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void exigeSenhaEntreQuatorzeE128Caracteres() {
        AdminCredentials credentials = new AdminCredentials();
        credentials.setUsername("admin");
        credentials.setPassword("short");
        assertFalse(validator.validate(credentials).isEmpty());

        credentials.setPassword("A".repeat(129));
        assertFalse(validator.validate(credentials).isEmpty());

        credentials.setPassword("senha-segura-2026");
        assertTrue(validator.validate(credentials).isEmpty());
    }

    @Test
    void impedeInicializacaoComSenhaFraca() {
        new ApplicationContextRunner()
                .withUserConfiguration(TestConfiguration.class)
                .withPropertyValues(
                        "app.security.username=admin",
                        "app.security.password=fraca"
                )
                .run(context -> assertNotNull(context.getStartupFailure()));
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(AdminCredentials.class)
    static class TestConfiguration {
    }
}

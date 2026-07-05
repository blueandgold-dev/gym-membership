package com.example.gymmembership.testsupport;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

@TestConfiguration
public class TestAuditingConfig {

    @Bean
    AuditorAware<String> securityAuditorAware() {
        return () -> Optional.of("test-staff@example.com");
    }
}

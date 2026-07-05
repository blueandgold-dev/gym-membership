package com.example.gymmembership.capstone;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CapstoneOpenApiConfig {

    @Bean
    OpenAPI gymMembershipOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Gym Membership Management API")
                        .version("chapter-14")
                        .description("Capstone API for testing member registration, enrollment, payment, renewal, search, dashboard, and expiration workflows."));
    }
}

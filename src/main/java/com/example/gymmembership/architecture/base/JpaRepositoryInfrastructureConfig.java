package com.example.gymmembership.architecture.base;

import com.example.gymmembership.GymMembershipApplication;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(
        basePackageClasses = GymMembershipApplication.class,
        repositoryBaseClass = BaseRepositoryImpl.class
)
public class JpaRepositoryInfrastructureConfig {
}

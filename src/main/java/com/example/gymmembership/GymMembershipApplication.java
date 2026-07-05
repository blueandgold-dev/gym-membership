package com.example.gymmembership;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class GymMembershipApplication {

    public static void main(String[] args) {
        SpringApplication.run(GymMembershipApplication.class, args);
    }
}

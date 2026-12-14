package com.aneesh.service;

import java.time.Clock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceApplication.class, args);
    }

    /** A bean, so that tests can choose the time. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}

package com.aneesh.seatflow;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("seatflow")
public record SeatFlowProperties(
        String jwtSecret,
        String adminPassword,
        String paymentUrl,
        Duration paymentTimeout,
        Duration holdTime) { }

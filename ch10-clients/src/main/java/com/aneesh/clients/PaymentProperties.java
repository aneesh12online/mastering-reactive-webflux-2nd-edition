package com.aneesh.clients;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("payments")
public record PaymentProperties(String baseUrl) { }

package com.aneesh.realtime;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.HandlerMapping;
import org.springframework.web.reactive.handler.SimpleUrlHandlerMapping;

@Configuration
public class SocketConfig {

    @Bean
    HandlerMapping webSockets(SeatSocketHandler seats) {
        return new SimpleUrlHandlerMapping(
                Map.of("/ws/seats", seats), -1);
    }
}

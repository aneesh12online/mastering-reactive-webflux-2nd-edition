package com.aneesh.web;

import static org.springframework.web.reactive.function.server.RequestPredicates.accept;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class EventRoutes {

    @Bean
    RouterFunction<ServerResponse> events(EventHandler handler) {
        return route()
                .path("/fn/events", events -> events
                        .GET("/stream", handler::stream)
                        .GET("/{id}", handler::one)
                        .GET(accept(MediaType.APPLICATION_JSON),
                                handler::list)
                        .POST(handler::create))
                .filter((request, next) -> {
                    request.exchange().getResponse().getHeaders()
                            .add("X-Style", "functional");
                    return next.handle(request);
                })
                .build();
    }
}

package com.reto.reactivo.infrastructure.adapter.in.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.web.reactive.function.server.RequestPredicates.accept;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class CapacidadRouter {

    @Bean
    public RouterFunction<ServerResponse> capacidadRoutes(CapacidadHandler handler) {
        return route()
                .POST("/capacidades", accept(APPLICATION_JSON), handler::crearCapacidad)
                .GET("/capacidades", accept(APPLICATION_JSON), handler::listarCapacidades)
                .GET("/capacidades/by-ids", accept(APPLICATION_JSON), handler::listarPorIds)
                .build();
    }
}

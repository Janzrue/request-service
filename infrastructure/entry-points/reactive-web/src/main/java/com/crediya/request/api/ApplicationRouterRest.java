package com.crediya.request.api;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class ApplicationRouterRest {

    private static final String BASE_PATH = "/api/v1/applications";
    private static final String PATH_ID = "/{id}";

    @Bean
    public RouterFunction<ServerResponse>applicationRoutes(ApplicationHandler handler) {
        return route(POST(BASE_PATH), handler::listenSaveApplication)
                .andRoute(GET(BASE_PATH), handler::listenFindAllApplications)
                .andRoute(GET(BASE_PATH + PATH_ID), handler::listenFindApplicationById)
                .andRoute(PUT(BASE_PATH), handler::listenEditApplication)
                .andRoute(DELETE(BASE_PATH + PATH_ID), handler::listenDeleteApplicationById);
    }
}

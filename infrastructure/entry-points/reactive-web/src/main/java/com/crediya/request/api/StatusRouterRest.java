package com.crediya.request.api;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class StatusRouterRest {

    private static final String BASE_PATH = "/api/v1/statuses";
    private static final String PATH_ID = "/{id}";

    @Bean
    public RouterFunction<ServerResponse> statusRoutes(StatusHandler statusHandler) {
        return route(POST(StatusHandler.RUTA_ESTADO), statusHandler::listenSaveStatus)
                .andRoute(GET(StatusHandler.RUTA_ESTADO), statusHandler::listenFindAllStatuses  );
    }

}

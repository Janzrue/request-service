package com.crediya.request.api;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class LoanTypeRouterRest {

    private static final String BASE_PATH = "/api/v1/loantypes";
    private static final String PATH_ID = "/{id}";

    @Bean
    public RouterFunction<ServerResponse> loanTypesRoutes(LoanTypeHandler loanTypeHandler) {
        return route(POST(BASE_PATH), loanTypeHandler::listenSaveLoanType)
                .andRoute(GET(BASE_PATH), loanTypeHandler::listenFindAllLoanTypes)
                .andRoute(GET(BASE_PATH + PATH_ID), loanTypeHandler::listenFindLoanTypeById);
    }
}

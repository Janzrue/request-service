package com.crediya.request.api;


import com.crediya.request.api.dto.StatusDTO;
import com.crediya.request.model.status.Status;
import com.crediya.request.usecase.status.StatusUseCase;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.stream.Collectors;



@Component
@RequiredArgsConstructor
public class StatusHandler {


    private static final Logger log = LoggerFactory.getLogger(StatusHandler.class);

    private  final StatusUseCase statusUseCase;

    public static final String RUTA_ESTADO = "/api/v1/statuses";


    public Mono<ServerResponse> listenSaveStatus(ServerRequest request) {
        return request.bodyToMono(Status.class)
                .flatMap(statusUseCase::saveStatus)
                .flatMap(saved -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(saved));
    }

    public Mono<ServerResponse> listenFindAllStatuses(ServerRequest request) {
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(statusUseCase.findAllStatuses(), Status.class);
    }
}

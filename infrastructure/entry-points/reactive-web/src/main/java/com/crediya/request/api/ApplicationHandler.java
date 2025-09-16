package com.crediya.request.api;


import com.crediya.request.api.dto.ApplicationDTO;
import com.crediya.request.api.mapper.ApplicationMapper;
import com.crediya.request.model.application.Application;
import com.crediya.request.model.constants.ApplicationConstants;
import com.crediya.request.model.enums.StateCode;
import com.crediya.request.model.loantype.gateways.LoantypeRepository;
import com.crediya.request.model.user.gateways.UserRepository;
import com.crediya.request.usecase.application.ApplicationUseCase;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;


@Component
@RequiredArgsConstructor
public class ApplicationHandler {

    private final ApplicationUseCase applicationUseCase;
    private final UserRepository userRepository;
    private final LoantypeRepository loantypeRepository;

    private static final Logger log = LoggerFactory.getLogger(ApplicationHandler.class);

    @Value("${jwt.secret}")
    private String jwtSecret;



    public Mono<ServerResponse>listenSaveApplication(ServerRequest request){
        log.info(ApplicationConstants.LOG_APPLICATION_RECEIVED_CREATE);

        String authHeader = request.headers().firstHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ServerResponse.status(401)
                    .bodyValue(ApplicationConstants.MSG_NO_TOKEN);
        }
        String token = authHeader.substring(7);

        Claims claims = getClaimsFromToken(token, jwtSecret);
        String email = claims.get("email", String.class);

        return request.bodyToMono(Application.class)
                .doOnNext(s -> log.debug(ApplicationConstants.LOG_BODY_RECEIVED, s))
                .flatMap(solicitud -> applicationUseCase.saveApplication(solicitud, token, email))
                .flatMap(s -> ServerResponse.status(201)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(s));
    }

    public Mono<ServerResponse> listenFindAllApplications(ServerRequest request) {
        log.info(ApplicationConstants.LOG_LIST_APPLICATIONS);
        Flux<Application> solicitudes = applicationUseCase.findAllApplications();
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(solicitudes, Application.class);
    }

    public Mono<ServerResponse> listReviewApplication(ServerRequest request) {
        String estadoParam = request.queryParam("estado").orElse(StateCode.PENDIENTE_REVISION.name());
        StateCode estado;
        try {
            estado = StateCode.valueOf(estadoParam);
        } catch (IllegalArgumentException e) {
            log.warn(ApplicationConstants.LOG_INVALID_STATUS, estadoParam);
            estado = StateCode.PENDIENTE_REVISION;
        }

        int page = request.queryParam("page").map(Integer::parseInt).orElse(0);
        int size = request.queryParam("size").map(Integer::parseInt).orElse(10);

        log.info(ApplicationConstants.LOG_LISTING_APPLICATIONS_STATUS, estado);

        String authHeader = request.headers().firstHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn(ApplicationConstants.MSG_NO_TOKEN);
            return ServerResponse.status(401).bodyValue(ApplicationConstants.MSG_NO_TOKEN);
        }

        String rawToken = authHeader.substring(7).trim();

        Claims claims;
        try {
            claims = getClaimsFromToken(rawToken, jwtSecret);
        } catch (Exception e) {
            log.warn(ApplicationConstants.MSG_TOKEN_INVALID + ": {}", e.getMessage());
            return ServerResponse.status(401).bodyValue(ApplicationConstants.MSG_TOKEN_INVALID);
        }

        List<String> roles = claims.get("roles", List.class);
        if (roles == null || (!roles.contains("ASESOR") && !roles.contains("ADMIN"))) {
            log.warn("Usuario sin permisos: roles={}", roles);
            return ServerResponse.status(403).bodyValue(ApplicationConstants.MSG_NO_PERMISSIONS);
        }

        long offset = (long) page * size;

        Mono<List<ApplicationDTO>> dataMono = applicationUseCase
            .findApplicationsByStatePaged(estado.getId(), offset, size)
            .flatMap(app -> Mono.zip(
                Mono.just(app),
                userRepository.findUserById(app.getIdUser(), rawToken),
                loantypeRepository.findLoanTypeById(app.getIdLoanType())
            ))
            .map(tuple -> ApplicationMapper.toResponse(tuple.getT1(), tuple.getT2(), tuple.getT3()))
            .collectList();

        Mono<Long> totalMono = applicationUseCase.countApplicationsByState(estado.getId());

        return Mono.zip(dataMono, totalMono)
            .flatMap(tuple -> {
                var response = java.util.Map.of(
                    "content", tuple.getT1(),
                    "page", page,
                    "size", size,
                    "totalElements", tuple.getT2()
                );
                return ServerResponse.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(response);
            })
            .doOnError(e -> log.error(ApplicationConstants.LOG_ERROR_LISTING_APPLICATIONS, e.getMessage()));
    }

    public Mono<ServerResponse> listenFindApplicationById(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        log.info(ApplicationConstants.LOG_APPLICATION_GET_ID, id);
        return applicationUseCase.findApplicationById(id)
                .flatMap(s -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(s))
                .switchIfEmpty(ServerResponse.notFound().build());
    }


    public Mono<ServerResponse> listenEditApplication(ServerRequest request) {
        log.info(ApplicationConstants.LOG_APPLICATION_EDIT);
        return request.bodyToMono(Application.class)
                .flatMap(applicationUseCase::editApplication)
                .flatMap(s -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(s));
    }


    public Mono<ServerResponse> listenDeleteApplicationById(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        log.info(ApplicationConstants.LOG_APPLICATION_DELETE, id);
        return applicationUseCase.deleteApplicationById(id)
                .then(ServerResponse.noContent().build());
    }

    private Claims getClaimsFromToken(String token, String secret) {
        return Jwts.parserBuilder()
                .setSigningKey(secret.getBytes(StandardCharsets.UTF_8))
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

}

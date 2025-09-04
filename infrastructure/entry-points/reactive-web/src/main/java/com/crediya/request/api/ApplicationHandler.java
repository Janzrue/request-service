package com.crediya.request.api;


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
        log.info(ApplicationConstants.LOG_APPLICATION_RECIBIDA_CREAR);

        String authHeader = request.headers().firstHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ServerResponse.status(401)
                    .bodyValue(ApplicationConstants.MSG_NO_TOKEN);
        }
        String token = authHeader.substring(7);

        return request.bodyToMono(Application.class)
                .doOnNext(s -> log.debug(ApplicationConstants.LOG_CUERPO_RECIBIDO, s))
                .flatMap(solicitud -> applicationUseCase.saveApplication(solicitud, token))
                .flatMap(s -> ServerResponse.status(201)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(s));
    }

    public Mono<ServerResponse> listenFindAllApplications(ServerRequest request) {
        log.info(ApplicationConstants.LOG_LISTAR_SOLICITUDES);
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
            log.warn(ApplicationConstants.LOG_ESTADO_INVALIDO, estadoParam);
            estado = StateCode.PENDIENTE_REVISION;
        }

        log.info(ApplicationConstants.LOG_LISTING_APPLICATIONS_ESTADO, estado);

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
            log.warn(ApplicationConstants.MSG_TOKEN_INVALIDO + ": {}", e.getMessage());
            return ServerResponse.status(401).bodyValue(ApplicationConstants.MSG_TOKEN_INVALIDO);
        }

        List<String> roles = claims.get("roles", List.class);
        if (roles == null || (!roles.contains("ASESOR") && !roles.contains("ADMIN"))) {
            log.warn("Usuario sin permisos: roles={}", roles);
            return ServerResponse.status(403).bodyValue(ApplicationConstants.MSG_SIN_PERMISOS);
        }

        return applicationUseCase.findApplicationsByStates(estado.getId())
                .flatMap(app -> Mono.zip(
                        Mono.just(app),
                        userRepository.findUserById(app.getIdUser(), rawToken),
                        loantypeRepository.findLoanTypeById(app.getIdLoanType())
                ))
                .map(tuple -> ApplicationMapper.toResponse(tuple.getT1(), tuple.getT2(), tuple.getT3()))
                .collectList()
                .flatMap(list -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(list))
                .doOnError(e -> log.error(ApplicationConstants.LOG_ERROR_LISTANDO_APLICACIONES, e.getMessage()));
    }

    public Mono<ServerResponse> listenFindApplicationById(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        log.info(ApplicationConstants.LOG_APPLICATION_OBTENER_ID, id);
        return applicationUseCase.findApplicationById(id)
                .flatMap(s -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(s))
                .switchIfEmpty(ServerResponse.notFound().build());
    }


    public Mono<ServerResponse> listenEditApplication(ServerRequest request) {
        log.info(ApplicationConstants.LOG_APPLICATION_EDITAR);
        return request.bodyToMono(Application.class)
                .flatMap(applicationUseCase::editApplication)
                .flatMap(s -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(s));
    }


    public Mono<ServerResponse> listenDeleteApplicationById(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        log.info(ApplicationConstants.LOG_APPLICATION_ELIMINAR, id);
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

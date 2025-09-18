package com.crediya.request.api;


import com.crediya.request.api.dto.ApplicationDTO;
import com.crediya.request.api.dto.DecisionDTO;
import com.crediya.request.api.mapper.ApplicationMapper;
import com.crediya.request.model.application.Application;
import com.crediya.request.model.constants.ApplicationConstants;
import com.crediya.request.model.enums.StateCode;
import com.crediya.request.model.loantype.gateways.LoantypeRepository;
import com.crediya.request.model.status.gateways.StatusRepository;
import com.crediya.request.model.user.gateways.UserRepository;
import com.crediya.request.usecase.application.ApplicationUseCase;
import com.crediya.request.usecase.exceptions.DomainExceptions;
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
    private final StatusRepository statusRepository;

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
                .flatMap(saved ->
                        // Zipear consultas: usuario y loan type (en paralelo)
                        Mono.zip(
                                userRepository.findUserById(saved.getIdUser(), token),
                                loantypeRepository.findLoanTypeById(saved.getIdLoanType())
                        ).map(tuple -> {
                            var user = tuple.getT1();
                            var loan = tuple.getT2();
                            // Mapear a DTO enriquecido
                            return ApplicationMapper.toResponse(saved, user, loan);
                        })
                )
                // 3) Responder con DTO enriquecido
                .flatMap(respDto -> ServerResponse.status(201)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(respDto));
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

    /**
     * PUT /api/v1/solicitud
     * Requiere rol ASESOR.
     * Body: DecisionRequest { idApplication, decision, observations }
     */
    public Mono<ServerResponse> listenDecide(ServerRequest request) {
        log.info(ApplicationConstants.LOG_DECISION_RECEIVED);

        // 1) Valida header Authorization: Bearer <token>
        String authHeader = request.headers().firstHeader(ApplicationConstants.HDR_AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith(ApplicationConstants.AUTH_HEADER_PREFIX)) {
            log.warn(ApplicationConstants.LOG_MISSING_BEARER);
            return ServerResponse.status(401).contentType(MediaType.TEXT_PLAIN)
                    .bodyValue(ApplicationConstants.MSG_NO_TOKEN);
        }
        String rawToken = authHeader.substring(ApplicationConstants.AUTH_HEADER_PREFIX.length()).trim();

        // 2) Parse claims del JWT (tolerante a distintos formatos de roles)
        final Claims claims;
        try {
            claims = getClaimsFromToken(rawToken, jwtSecret);
        } catch (Exception e) {
            log.warn("{}: {}", ApplicationConstants.MSG_TOKEN_INVALID, e.getMessage());
            return ServerResponse.status(401).contentType(MediaType.TEXT_PLAIN)
                    .bodyValue(ApplicationConstants.MSG_TOKEN_INVALID);
        }

        // 3) Verifica rol ASESOR (acepta String, Lista<String>, y Lista<Map> tipo {"authority": "..."/"role": "..."})
        if (!hasAsesorRole(claims.get("roles"))) {
            return ServerResponse.status(403).contentType(MediaType.TEXT_PLAIN)
                    .bodyValue(ApplicationConstants.MSG_DECISION_FORBIDDEN);
        }

        // 4) Toma o genera Correlation-Id
        String correlationId = request.headers().firstHeader(ApplicationConstants.HDR_CORRELATION_ID);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = java.util.UUID.randomUUID().toString();
        }

        // 5) Lee body y ejecuta caso de uso
        final String corrId = correlationId;

        // Nota: forzamos application/json para parseo correcto
        return request.bodyToMono(DecisionDTO.class)
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Empty body corr={}", corrId);
                    return Mono.error(new DomainExceptions.ValidationException("Empty or invalid body"));
                }))
                .flatMap(dto -> {
                    // Validaciones mínimas de DTO
                    if (dto.getIdApplication() == null) {
                        return Mono.error(new DomainExceptions.ValidationException("idApplication is mandatory"));
                    }
                    if (dto.getDecision() == null || dto.getDecision().isBlank()) {
                        return Mono.error(new DomainExceptions.ValidationException(ApplicationConstants.MSG_DECISION_ALLOWED));
                    }

                    final StateCode state;
                    try {
                        // Acepta “aprobada”/“rechazada” en cualquier case
                        state = StateCode.valueOf(dto.getDecision().trim().toUpperCase());
                    } catch (IllegalArgumentException ex) {
                        return Mono.error(new DomainExceptions.ValidationException(ApplicationConstants.MSG_DECISION_ALLOWED));
                    }

                        return applicationUseCase.decide(dto.getIdApplication(), state, rawToken, corrId, dto.getObservations());
                })
                .flatMap(saved -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .headers(h -> h.add(ApplicationConstants.HDR_CORRELATION_ID, corrId)) // devolvemos el correlation-id
                        .bodyValue(saved))
                .onErrorResume(DomainExceptions.NotFound.class,
                        e -> ServerResponse.status(404)
                                .contentType(MediaType.TEXT_PLAIN)
                                .headers(h -> h.add(ApplicationConstants.HDR_CORRELATION_ID, corrId))
                                .bodyValue(e.getMessage()))
                .onErrorResume(DomainExceptions.ValidationException.class,
                        e -> ServerResponse.badRequest()
                                .contentType(MediaType.TEXT_PLAIN)
                                .headers(h -> h.add(ApplicationConstants.HDR_CORRELATION_ID, corrId))
                                .bodyValue(e.getMessage()))
                // Si el publisher SQS explota, lo tratamos como 502 (upstream de mensajería)
                .onErrorResume(software.amazon.awssdk.core.exception.SdkException.class,
                        e -> {
                            log.error("Fallo SQS corr={} err={}", corrId, e.toString());
                            return ServerResponse.status(502)
                                    .contentType(MediaType.TEXT_PLAIN)
                                    .headers(h -> h.add(ApplicationConstants.HDR_CORRELATION_ID, corrId))
                                    .bodyValue("Error publicando la decisión. Intenta nuevamente.");
                        })
                .onErrorResume(e -> {
                    log.error("{} corr={} err={}", ApplicationConstants.MSG_DECISION_PROCESS_ERROR, corrId, e.toString());
                    return ServerResponse.status(500)
                            .contentType(MediaType.TEXT_PLAIN)
                            .headers(h -> h.add(ApplicationConstants.HDR_CORRELATION_ID, corrId))
                            .bodyValue(ApplicationConstants.MSG_DECISION_PROCESS_ERROR);
                });
    }

    /**
     * Extrae el rol ASESOR desde distintos formatos posibles dentro del claim "roles".
     */
    @SuppressWarnings("unchecked")
    private boolean hasAsesorRole(Object rolesClaim) {
        if (rolesClaim == null) return false;

        // 1) String simple: "ASESOR,OTRO" o "ASESOR"
        if (rolesClaim instanceof String s) {
            for (String part : s.split(",")) {
                if ("ASESOR".equalsIgnoreCase(part.trim())) return true;
            }
            return false;
        }

        // 2) Lista de Strings
        if (rolesClaim instanceof java.util.Collection<?> col) {
            for (Object o : col) {
                if (o instanceof String s && "ASESOR".equalsIgnoreCase(s)) return true;
                if (rolesClaim instanceof java.util.Map<?, ?> m) {
                    Object v = m.get("authority");
                    if (v == null) {
                        v = m.get("role");
                    }
                    return (v instanceof String sv) && "ASESOR".equalsIgnoreCase(sv);
                }
            }
            return false;
        }

        // 3) Mapa único { "authority": "ASESOR" } o { "role": "ASESOR" }
        if (rolesClaim instanceof java.util.Map<?, ?> m) {
            Object v = m.get("authority");
            if (v == null) {
                v = m.get("role");
            }
            return (v instanceof String sv) && "ASESOR".equalsIgnoreCase(sv);
        }

        return false;
    }

}

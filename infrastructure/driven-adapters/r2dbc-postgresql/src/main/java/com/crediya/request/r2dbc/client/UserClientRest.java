package com.crediya.request.r2dbc.client;

import com.crediya.request.model.constants.ApplicationConstants;
import com.crediya.request.model.user.User;
import com.crediya.request.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Implementación de UsuarioClient que consume el micro de autenticación
 * mediante REST usando WebClient.
 */
@Component
@RequiredArgsConstructor
public class UserClientRest implements UserRepository {

    private static final Logger log = LoggerFactory.getLogger(UserClientRest.class);

    private final WebClient webClient; // Configurado con baseUrl del micro de autenticación

    @Override
    public Mono<User> findUserById(Long id, String token) {
        log.info(ApplicationConstants.LOG_GET_USER, id);
        return webClient.get()
                .uri(ApplicationConstants.URI_GET_USER_BY_ID, id)
                .header("Authorization", ApplicationConstants.AUTH_HEADER_PREFIX + token)
                .retrieve()
                .bodyToMono(User.class)
                .doOnSuccess(u -> log.info(ApplicationConstants.LOG_USER_FOUND_OK, u))
                .doOnError(e -> log.error(ApplicationConstants.LOG_ERROR_CONSULTA_USER, e.getMessage()));
    }

    @Override
    public Mono<Boolean> existsByEmail(String email, String token) {
        log.info(ApplicationConstants.LOG_VERIFICATE_EMAIL, email);
        return webClient.get()
                .uri(ApplicationConstants.URI_EXISTS_EMAIL, email)
                .header("Authorization", ApplicationConstants.AUTH_HEADER_PREFIX + token)
                .retrieve()
                .bodyToMono(EmailExistsResponse.class) // map a la clase que contiene "exists"
                .map(EmailExistsResponse::exists)      // extrae el Boolean
                .doOnSuccess(exists -> log.info(ApplicationConstants.LOG_EMAIL_EXIST, email, exists))
                .doOnError(e -> log.error(ApplicationConstants.LOG_ERROR_VERIFICATE_EMAIL, e.getMessage()));
    }

    /**
     * DTO interno para deserializar la respuesta JSON { "exists": true }.
     */
    private static record EmailExistsResponse(Boolean exists) {}
}

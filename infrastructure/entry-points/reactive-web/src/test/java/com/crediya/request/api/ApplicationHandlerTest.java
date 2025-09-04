package com.crediya.request.api;

import com.crediya.request.model.application.Application;
import com.crediya.request.model.loantype.gateways.LoantypeRepository;
import com.crediya.request.model.user.gateways.UserRepository;
import com.crediya.request.usecase.application.ApplicationUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ApplicationHandlerTest {

    private ApplicationUseCase useCase;
    private UserRepository userRepository;
    private LoantypeRepository loantypeRepository;
    private ApplicationHandler handler;
    private WebTestClient client;

    @BeforeEach
    void setup() {
        useCase = Mockito.mock(ApplicationUseCase.class);
        handler = new ApplicationHandler(useCase, userRepository, loantypeRepository);
        client = WebTestClient.bindToRouterFunction(new ApplicationRouterRest().applicationRoutes(handler)).build();
    }

    @Test
    void crearSolicitud_Exitoso() {
        Application solicitud = new Application();
        solicitud.setAmount(1000);

        //when(useCase.saveApplication(any())).thenReturn(Mono.just(solicitud));

        client.post()
                .uri("/api/v1/applications")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(solicitud)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Application.class)
                .isEqualTo(solicitud);
    }

    @Test
    void listarSolicitudes_Exitoso() {
        Application s1 = new Application();
        Application s2 = new Application();
        when(useCase.findAllApplications()).thenReturn(Flux.just(s1, s2));

        client.get()
                .uri("/api/v1/applications")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Application.class)
                .hasSize(2);

    }
}

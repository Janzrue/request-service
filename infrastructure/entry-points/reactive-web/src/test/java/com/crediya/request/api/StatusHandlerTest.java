package com.crediya.request.api;

import com.crediya.request.model.status.Status;
import com.crediya.request.usecase.status.StatusUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class StatusHandlerTest {

    private StatusUseCase useCase;
    private StatusHandler handler;
    private WebTestClient client;

    @BeforeEach
    void setup() {
        useCase = Mockito.mock(StatusUseCase.class);
        handler = new StatusHandler(useCase);
        client = WebTestClient.bindToRouterFunction(new StatusRouterRest().statusRoutes(handler)).build();
    }


    @Test
    void createEstado_Exitoso() {
        Status estado = new Status();
        estado.setName("Pendiente");

        when(useCase.saveStatus(any())).thenReturn(Mono.just(estado));

        client.post()
                .uri("/api/v1/statuses")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(estado)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Status.class)
                .isEqualTo(estado);
    }

    @Test
    void listEstados_Exitoso() {
        Status estado1 = new Status();
        Status estado2 = new Status();
        when(useCase.findAllStatuses()).thenReturn(Flux.just(estado1, estado2));

        client.get()
                .uri("/api/v1/statuses")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Status.class)
                .hasSize(2);
    }
}

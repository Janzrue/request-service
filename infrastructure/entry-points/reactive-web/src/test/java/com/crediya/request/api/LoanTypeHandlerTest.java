package com.crediya.request.api;

import com.crediya.request.model.loantype.LoanType;
import com.crediya.request.usecase.loantype.LoantypeUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class LoanTypeHandlerTest {

    private LoantypeUseCase useCase;
    private LoanTypeHandler handler;
    private WebTestClient client;

    @BeforeEach
    void setup() {
        useCase = Mockito.mock(LoantypeUseCase.class);
        handler = new LoanTypeHandler(useCase);
        client = WebTestClient.bindToRouterFunction(new LoanTypeRouterRest().loanTypesRoutes(handler)).build();
    }

    @Test
    void crearTipoPrestamo_Exitoso() {
        LoanType tipo = new LoanType();
        tipo.setName("Personal");
        tipo.setMinAmount(1000);
        tipo.setMaxAmount(5000);
        tipo.setInterestRate(2);

        when(useCase.saveLoanType(any())).thenReturn(Mono.just(tipo));

        client.post()
                .uri("/api/v1/loantypes")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(tipo)
                .exchange()
                .expectStatus().isOk()
                .expectBody(LoanType.class)
                .isEqualTo(tipo);
    }

    @Test
    void listarTiposPrestamo_Exitoso() {
        LoanType t1 = new LoanType();
        LoanType t2 = new LoanType();
        when(useCase.findAllLoanTypes()).thenReturn(Flux.just(t1, t2));

        client.get()
                .uri("/api/v1/loantypes")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(LoanType.class)
                .hasSize(2);
    }

}

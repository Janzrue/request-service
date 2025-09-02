package com.crediya.request.usecase.status;

import com.crediya.request.model.status.Status;
import com.crediya.request.model.status.gateways.StatusRepository;
import com.crediya.request.usecase.exceptions.DomainExceptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

public class StatusUseCaseTest {
    private StatusRepository statusRepository;
    private StatusUseCase statusUseCase;

    @BeforeEach
    void setup() {
        statusRepository = Mockito.mock(StatusRepository.class);
        statusUseCase = new StatusUseCase(statusRepository);
    }

    @Test
    void saveStatus_Success() {
        Status status = new Status(null, "Pendiente", "Estado inicial");
        Status statusSaved = new Status(1L, "Pendiente", "Estado inicial");

        when(statusRepository.saveStatus(any())).thenReturn(Mono.just(statusSaved));

        StepVerifier.create(statusUseCase.saveStatus(status))
                .expectNextMatches(e -> e.getId().equals(1L))
                .verifyComplete();

        verify(statusRepository, times(1)).saveStatus(status);
    }

    @Test
    void saveStatus_MissingData() {
        Status estado = new Status(null, null, null);

        StepVerifier.create(statusUseCase.saveStatus(estado))
                .expectErrorSatisfies(e -> assertTrue(e instanceof DomainExceptions.RequiredInformation))
                .verify();
    }

    @Test
    void findAllStatuses_Success() {
        Status e1 = new Status(1L, "Pendiente", "Estado inicial");
        Status e2 = new Status(2L, "Aprobado", "Estado aprobado");

        when(statusRepository.findAllStatuses()).thenReturn(Flux.fromIterable(List.of(e1, e2)));

        StepVerifier.create(statusUseCase.findAllStatuses())
                .expectNext(e1, e2)
                .verifyComplete();

        verify(statusRepository, times(1)).findAllStatuses();
    }
}

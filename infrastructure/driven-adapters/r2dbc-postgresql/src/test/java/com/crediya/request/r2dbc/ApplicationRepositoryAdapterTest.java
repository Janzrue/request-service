package com.crediya.request.r2dbc;

import com.crediya.request.model.application.Application;
import com.crediya.request.r2dbc.entity.ApplicationEntity;
import com.crediya.request.r2dbc.mapper.ApplicationR2dbcMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ApplicationRepositoryAdapterTest {

    private ApplicationReactiveRepository reactiveRepository;
    private ApplicationR2dbcMapper mapper;
    private TransactionalOperator transactionalOperator;
    private ApplicationRepositoryAdapter adapter;

    @BeforeEach
    void setup() {
        reactiveRepository = Mockito.mock(ApplicationReactiveRepository.class);
        mapper = Mockito.mock(ApplicationR2dbcMapper.class);
        transactionalOperator = Mockito.mock(TransactionalOperator.class);

        adapter = new ApplicationRepositoryAdapter(reactiveRepository, mapper, transactionalOperator);
    }

    @Test
    void saveSolicitud_Exitoso() {
        Application solicitud = new Application();
        solicitud.setAmount(1000);

        when(mapper.toEntity(any())).thenReturn(new ApplicationEntity());
        when(mapper.toModel(any())).thenReturn(solicitud);
        when(reactiveRepository.save(any())).thenReturn(Mono.just(new ApplicationEntity()));
        when(transactionalOperator.transactional(any(Mono.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StepVerifier.create(adapter.save(solicitud))
                .expectNext(solicitud)
                .verifyComplete();
    }

    @Test
    void findAllSolicitudes_Exitoso() {
        Application solicitud = new Application();
        when(reactiveRepository.findAll()).thenReturn(Flux.just(new ApplicationEntity()));
        when(mapper.toModel(any())).thenReturn(solicitud);

        StepVerifier.create(adapter.findAll())
                .expectNext(solicitud)
                .verifyComplete();
    }

    @Test
    void findById_Exitoso() {
        Application solicitud = new Application();
        when(reactiveRepository.findById(1L)).thenReturn(Mono.just(new ApplicationEntity()));
        when(mapper.toModel(any())).thenReturn(solicitud);

        StepVerifier.create(adapter.findById(1L))
                .expectNext(solicitud)
                .verifyComplete();
    }

    @Test
    void delete_Exitoso() {
        when(reactiveRepository.deleteById(1L)).thenReturn(Mono.empty());
        when(transactionalOperator.transactional(any(Mono.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StepVerifier.create(adapter.deleteApplicationById(1L))
                .verifyComplete();
    }

}

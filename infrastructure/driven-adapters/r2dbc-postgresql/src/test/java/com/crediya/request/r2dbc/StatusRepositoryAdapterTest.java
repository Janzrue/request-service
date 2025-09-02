package com.crediya.request.r2dbc;

import com.crediya.request.model.status.Status;
import com.crediya.request.r2dbc.entity.StatusEntity;
import com.crediya.request.r2dbc.mapper.StatusMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class StatusRepositoryAdapterTest {

    private StatusReactiveRepository reactiveRepository;
    private StatusMapper mapper;
    private StatusRepositoryAdapter adapter;

    @BeforeEach
    void setup() {
        reactiveRepository = Mockito.mock(StatusReactiveRepository.class);
        mapper = Mockito.mock(StatusMapper.class);
        adapter = new StatusRepositoryAdapter(reactiveRepository, mapper);
    }

    @Test
    void saveEstado_Exitoso() {
        Status estado = new Status();
        when(mapper.toEntity(any())).thenReturn(new StatusEntity());
        when(mapper.toModel(any())).thenReturn(estado);
        when(reactiveRepository.save(any())).thenReturn(Mono.just(new StatusEntity()));

        StepVerifier.create(adapter.save(estado))
                .expectNext(estado)
                .verifyComplete();
    }

    @Test
    void findAllEstados_Exitoso() {
        Status estado = new Status();
        when(reactiveRepository.findAll()).thenReturn(Flux.just(new StatusEntity()));
        when(mapper.toModel(any())).thenReturn(estado);

        StepVerifier.create(adapter.findAll())
                .expectNext(estado)
                .verifyComplete();
    }

    @Test
    void findById_Exitoso() {
        Status estado = new Status();
        when(reactiveRepository.findById(1L)).thenReturn(Mono.just(new StatusEntity()));
        when(mapper.toModel(any())).thenReturn(estado);

        StepVerifier.create(adapter.findById(1L))
                .expectNext(estado)
                .verifyComplete();
    }
}

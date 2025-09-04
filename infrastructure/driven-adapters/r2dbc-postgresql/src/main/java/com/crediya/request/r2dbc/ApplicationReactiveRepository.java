package com.crediya.request.r2dbc;

import com.crediya.request.r2dbc.entity.ApplicationEntity;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.util.List;

// TODO: This file is just an example, you should delete or modify it
public interface ApplicationReactiveRepository extends
        ReactiveCrudRepository<ApplicationEntity, Long>,
        ReactiveQueryByExampleExecutor<ApplicationEntity> {

    Flux<ApplicationEntity> findByIdUser(Long userDocument);
    Flux<ApplicationEntity> findByIdStatus(String idState);
    Flux<ApplicationEntity> findByIdStatusIn(List<Long> status);
}

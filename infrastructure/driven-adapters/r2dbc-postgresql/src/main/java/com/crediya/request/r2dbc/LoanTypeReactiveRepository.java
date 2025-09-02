package com.crediya.request.r2dbc;

import com.crediya.request.r2dbc.entity.LoanTypeEntity;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

// TODO: This file is just an example, you should delete or modify it
public interface LoanTypeReactiveRepository extends
        ReactiveCrudRepository<LoanTypeEntity, Long>,
        ReactiveQueryByExampleExecutor<LoanTypeEntity> {

    Mono<Boolean> existsByNameIgnoreCase(String name);

}

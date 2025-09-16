package com.crediya.request.r2dbc;

import com.crediya.request.r2dbc.entity.ApplicationEntity;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.data.r2dbc.repository.Query;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

// TODO: This file is just an example, you should delete or modify it
public interface ApplicationReactiveRepository extends
        ReactiveCrudRepository<ApplicationEntity, Long>,
        ReactiveQueryByExampleExecutor<ApplicationEntity> {

    Flux<ApplicationEntity> findByIdUser(Long userDocument);
    Flux<ApplicationEntity> findByIdStatus(String idState);


    @Query("SELECT * FROM applications WHERE id_status = :idStatus OFFSET :offset LIMIT :limit")
    Flux<ApplicationEntity> findByIdStatusPaged(Long idStatus, long offset, int limit);

    @Query("SELECT COUNT(*) FROM applications WHERE id_status = :idStatus")
    Mono<Long> countByIdStatus(Long idStatus);
}

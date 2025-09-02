package com.crediya.request.model.status.gateways;

import com.crediya.request.model.status.Status;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface StatusRepository {

    Mono<Status> saveStatus(Status status);
    Flux<Status> findAllStatuses();
    Mono<Status> findStatusById(Long id);
}

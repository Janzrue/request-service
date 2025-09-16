package com.crediya.request.model.application.gateways;

import com.crediya.request.model.application.Application;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ApplicationRepository {

    Mono<Application> saveApplication(Application application);
    Flux<Application> findAllApplications();
    Mono<Application> findApplicationById(Long id);
    Mono<Void> deleteApplicationById(Long id);
    Flux<Application> findApplicationsByStatePaged(Long idStatus, long offset, int limit);
    Mono<Long> countApplicationsByState(Long idStatus);
}

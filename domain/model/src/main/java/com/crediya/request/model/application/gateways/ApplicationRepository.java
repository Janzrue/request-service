package com.crediya.request.model.application.gateways;

import com.crediya.request.model.application.Application;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ApplicationRepository {

    Mono<Application> saveApplication(Application application);
    Flux<Application> findAllApplications();
    Mono<Application> findApplicationById(Long id);
    Mono<Void> deleteApplicationById(Long id);
}

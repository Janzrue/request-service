package com.crediya.request.api;


import com.crediya.request.model.application.Application;
import com.crediya.request.usecase.application.ApplicationUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Component
@RequiredArgsConstructor
public class ApplicationHandler {

    private static final Logger log = LoggerFactory.getLogger(ApplicationHandler.class);
    private final ApplicationUseCase applicationUseCase;

    public Mono<ServerResponse>listenSaveApplication(ServerRequest request){
        log.debug("Saving application: {}", request);
        return request.bodyToMono(Application.class)
                .doOnNext(s -> log.debug("Body received: {}", s))
                .flatMap(applicationUseCase::saveApplication)
                .flatMap(s -> {
                    log.info("Saved application with Id: {}", s.getId());
                    return ServerResponse.ok()
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(s);
                });
    }

    public Mono<ServerResponse> listenFindAllApplications(ServerRequest request) {
        log.info("Finding all applications");
        Flux<Application> solicitudes = applicationUseCase.findAllApplications();
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(solicitudes, Application.class);
    }


    public Mono<ServerResponse> listenFindApplicationById(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        log.info("Finding application by Id: {}", id);
        return applicationUseCase.findApplicationById(id)
                .flatMap(s -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(s))
                .switchIfEmpty(ServerResponse.notFound().build());
    }


    public Mono<ServerResponse> listenEditApplication(ServerRequest request) {
        log.info("Editing application: {}", request);
        return request.bodyToMono(Application.class)
                .flatMap(applicationUseCase::editApplication)
                .flatMap(s -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(s));
    }


    public Mono<ServerResponse> listenDeleteApplicationById(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        log.info("Deleting application by Id: {}", id);
        return applicationUseCase.deleteApplicationById(id)
                .then(ServerResponse.noContent().build());
    }

}

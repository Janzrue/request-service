package com.crediya.request.usecase.status;

import com.crediya.request.model.constants.ApplicationConstants;
import com.crediya.request.model.status.Status;
import com.crediya.request.model.status.gateways.StatusRepository;
import com.crediya.request.usecase.exceptions.DomainExceptions;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class StatusUseCase {

    private final StatusRepository statusRepository;

    public Mono<Status> saveStatus(Status status){
        if (status.getName() == null || status.getDescription() == null) {
            return Mono.error(new DomainExceptions.RequiredInformation(
                    ApplicationConstants.ERROR_NAME_DESCRIPTION_REQUIRED));
        }
        return statusRepository.saveStatus(status);
    }

    public Flux<Status> findAllStatuses(){
        return statusRepository.findAllStatuses();
    }
}

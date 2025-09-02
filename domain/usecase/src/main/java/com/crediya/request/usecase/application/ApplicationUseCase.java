package com.crediya.request.usecase.application;

import com.crediya.request.model.application.Application;
import com.crediya.request.model.application.gateways.ApplicationRepository;
import com.crediya.request.model.loantype.gateways.LoantypeRepository;
import com.crediya.request.usecase.exceptions.DomainExceptions;
import lombok.RequiredArgsConstructor;

import lombok.extern.java.Log;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Log
@RequiredArgsConstructor
public class ApplicationUseCase {

    private final ApplicationRepository applicationRepository;
    private final LoantypeRepository loantypeRepository;

    public Mono<Application> saveApplication(Application application) {
        log.info("Initiating application creation for the user: {}" + application.getUserEmail());

        // Validaciones básicas
        if (application.getAmount() == null || application.getTermInMonths() == null || application.getUserEmail() == null) {
            return Mono.error(new DomainExceptions.RequiredInformation("amount, termInMonths and UserEmail are requerided") {
            });
        }

        if (application.getIdLoanType() == null) {
            return Mono.error(new DomainExceptions.RequiredInformation("You must indicate the type of loan"));
        }

        // Validar tipo de préstamo
        return loantypeRepository.findLoanTypeById(application.getIdLoanType())
                .switchIfEmpty(Mono.error(new DomainExceptions.LoanTypeDoesNotExist("Loan type not found")))
                .flatMap(lt -> applicationRepository.saveApplication(application))
                .doOnSuccess(s -> log.info("Request created with ID: {}" + s.getId()))
                .doOnError(e -> log.warning("Error creating request: {}" + e.getMessage()));
    }



    public Flux<Application> findAllApplications() {
        return applicationRepository.findAllApplications();
    }

    public Mono<Application> findApplicationById(Long id) {
        return applicationRepository.findApplicationById(id)
                .switchIfEmpty(Mono.error(new DomainExceptions.NotFound("Request not found")));
    }

    public Mono<Application> editApplication(Application solicitud) {
        return applicationRepository.findApplicationById(solicitud.getId())
                .switchIfEmpty(Mono.error(new DomainExceptions.NotFound("Request not found for editing")))
                .flatMap(existing -> applicationRepository.saveApplication(solicitud));
    }

    public Mono<Void> deleteApplicationById(Long id) {
        return applicationRepository.deleteApplicationById(id);
    }
}

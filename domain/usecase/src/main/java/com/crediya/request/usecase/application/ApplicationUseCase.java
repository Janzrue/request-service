package com.crediya.request.usecase.application;

import com.crediya.request.model.application.Application;
import com.crediya.request.model.application.gateways.ApplicationRepository;
import com.crediya.request.model.constants.ApplicationConstants;
import com.crediya.request.model.enums.StateCode;
import com.crediya.request.model.loantype.LoanType;
import com.crediya.request.model.loantype.gateways.LoantypeRepository;
import com.crediya.request.model.user.gateways.UserRepository;
import com.crediya.request.usecase.exceptions.DomainExceptions;
import lombok.RequiredArgsConstructor;

import lombok.extern.java.Log;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Caso de uso para crear una nueva Solicitud de préstamo.
 * Contiene las reglas de negocio y validaciones.
 * Se integra con micro de autenticación para validar usuarios.
 */

@Log
@RequiredArgsConstructor
public class ApplicationUseCase {

    private final ApplicationRepository applicationRepository;
    private final LoantypeRepository loantypeRepository;
    private final UserRepository userClient;

    public Mono<Application> saveApplication(Application application, String token) {
        log.info(ApplicationConstants.LOG_START_CREATION + application.getUserEmail());

        if (application.getAmount() == null || application.getTermInMonths() == null || application.getUserEmail() == null) {
            return Mono.error(new DomainExceptions.RequiredInformation(
                    ApplicationConstants.MSG_MANDATORY_FIELDS));
        }

        if (application.getIdLoanType() == null) {
            return Mono.error(new DomainExceptions.RequiredInformation(
                    ApplicationConstants.MSG_LOAN_TYPE_REQUIRED));
        }

        return userClient.findUserById(application.getIdUser(), token)
                .flatMap(user -> {
                    log.info(ApplicationConstants.LOG_USER_FOUND_OK + user);

                    // Validación: el email del usuario debe coincidir con el user_email de la solicitud
                    if (!application.getUserEmail().equals(user.getEmail())) {
                        return Mono.error(new DomainExceptions.ValidationException(
                                ApplicationConstants.MSG_EMAIL_NOT_EQUALS));
                    }

                    return userClient.existsByEmail(application.getUserEmail(), token)
                            .flatMap(exists -> {
                                log.info(ApplicationConstants.LOG_EMAIL_EXISTS + exists);

                                if (!exists) {
                                    return Mono.error(new DomainExceptions.ValidationException(
                                            ApplicationConstants.MSG_EMAIL_NOT_FOUND));
                                }

                                return loantypeRepository.findLoanTypeById(application.getIdLoanType())
                                        .switchIfEmpty(Mono.error(new DomainExceptions.LoanTypeDoesNotExist(
                                                ApplicationConstants.MSG_LOAN_TYPE_NOT_FOUND)))
                                        .flatMap(tipoPrestamo -> validateAmount(application, tipoPrestamo))
                                        .flatMap(validada -> {
                                            validada.setIdStatus(StateCode.PENDIENTE_REVISION.getId());
                                            return applicationRepository.saveApplication(validada);
                                        });
                            });
                })
                .doOnSuccess(s -> log.info(ApplicationConstants.LOG_APP_CREATED + s.getId()))
                .doOnError(e -> log.warning(ApplicationConstants.LOG_CREATION_ERROR + e.getMessage()));
    }

    private Mono<Application> validateAmount(Application application, LoanType loanType) {
        if (application.getAmount().compareTo(loanType.getMinAmount()) < 0 ||
                application.getAmount().compareTo(loanType.getMaxAmount()) > 0) {
            return Mono.error(new DomainExceptions.AmountOutOfRange(
                    ApplicationConstants.MSG_AMOUNT_OUT_OF_RANGE));
        }
        return Mono.just(application);
    }

    public Flux<Application> findAllApplications() {
        return applicationRepository.findAllApplications();
    }

    public Mono<Application> findApplicationById(Long id) {
        return applicationRepository.findApplicationById(id)
                .switchIfEmpty(Mono.error(new DomainExceptions.NotFound(
                        ApplicationConstants.MSG_APPLICATION_NOT_FOUND)));
    }

    public Mono<Application> editApplication(Application application) {
        return applicationRepository.findApplicationById(application.getId())
                .switchIfEmpty(Mono.error(new DomainExceptions.NotFound(
                        ApplicationConstants.MSG_APPLICATION_NOT_FOUND_EDIT)))
                .flatMap(existing -> applicationRepository.saveApplication(application));
    }

    public Flux<Application> findApplicationForReview() {
        List<Long> statesReview = List.of(
                StateCode.PENDIENTE_REVISION.getId(),
                StateCode.RECHAZADA.getId(),
                StateCode.REVISION_MANUAL.getId()
        );
        return applicationRepository.findApplicationByStates(statesReview);
    }

    public Flux<Application> findApplicationsByStates(Long idEstado) {
        return applicationRepository.findApplicationByStates(List.of(idEstado));
    }

    public Mono<Void> deleteApplicationById(Long id) {
        return applicationRepository.deleteApplicationById(id);
    }
}

package com.crediya.request.usecase.application;

import com.crediya.request.model.application.Application;
import com.crediya.request.model.application.gateways.ApplicationRepository;
import com.crediya.request.model.loantype.LoanType;
import com.crediya.request.model.loantype.gateways.LoantypeRepository;
import com.crediya.request.usecase.exceptions.DomainExceptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class ApplicationUseCaseTest {

    private ApplicationRepository applicationRepository;
    private LoantypeRepository loantypeRepository;
    private ApplicationUseCase applicationUseCase;

    @BeforeEach
    void setUp() {
        applicationRepository = Mockito.mock(ApplicationRepository.class);
        loantypeRepository = Mockito.mock(LoantypeRepository.class);
        applicationUseCase = new ApplicationUseCase(applicationRepository, loantypeRepository, null);
    }

    @Test
    void createApplication_Success() {
        Application application = Application.builder()
                .amount(5000)
                .termInMonths(12)
                .userEmail("test@mail.com")
                .idLoanType(1L)
                .build();

        LoanType loanType = LoanType.builder()
                .id(1L)
                .minAmount(1000)
                .maxAmount(10000)
                .build();

        when(loantypeRepository.findLoanTypeById(1L)).thenReturn(Mono.just(loanType));
        when(applicationRepository.saveApplication(any(Application.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(applicationUseCase.saveApplication(application, "token-fake"))
                .expectNextMatches(s -> s.getIdStatus() != null)
                .verifyComplete();
    }

    @Test
    void crearApplication_LoanTypeDoesNotExist() {
        Application application = Application.builder()
                .amount(5000)
                .termInMonths(12)
                .userEmail("test@mail.com")
                .idLoanType(99L)
                .build();

        when(loantypeRepository.findLoanTypeById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(applicationUseCase.saveApplication(application, "token-fake"))
                .expectErrorMatches(throwable -> throwable instanceof DomainExceptions.LoanTypeDoesNotExist)
                .verify();
    }

}

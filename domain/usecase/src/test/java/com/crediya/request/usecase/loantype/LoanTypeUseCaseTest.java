package com.crediya.request.usecase.loantype;

import com.crediya.request.model.loantype.LoanType;
import com.crediya.request.model.loantype.gateways.LoantypeRepository;
import com.crediya.request.usecase.exceptions.DomainExceptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class LoanTypeUseCaseTest {

    private LoantypeRepository repository;
    private LoantypeUseCase useCase;

    @BeforeEach
    void setup() {
        repository = mock(LoantypeRepository.class);
        useCase = new LoantypeUseCase(repository);
    }

    @Test
    void saveLoanType_Success() {
        LoanType tipo = LoanType.builder()
                .name("Personal")
                .minAmount(1000)
                .maxAmount(5000)
                .interestRate(5)
                .autoValidation(true)
                .build();

        when(repository.existsByNameIgnoreCase("Personal")).thenReturn(Mono.just(false));
        when(repository.saveLoanType(any(LoanType.class))).thenReturn(Mono.just(tipo));

        StepVerifier.create(useCase.saveLoanType(tipo))
                .expectNext(tipo)
                .verifyComplete();

        verify(repository, times(1)).existsByNameIgnoreCase("Personal");
        verify(repository, times(1)).saveLoanType(tipo);
    }

    @Test
    void saveLoanType_ErrorExistingName() {
        LoanType tipo = LoanType.builder()
                .name("Personal")
                .minAmount(1000)
                .maxAmount(5000)
                .interestRate(5)
                .build();

        when(repository.existsByNameIgnoreCase("Personal")).thenReturn(Mono.just(true));

        StepVerifier.create(useCase.saveLoanType(tipo))
                .expectErrorMatches(throwable ->
                        throwable instanceof DomainExceptions.RequiredInformation &&
                                throwable.getMessage().equals("Ya existe un type de préstamo con ese nombre"))
                .verify();

        verify(repository, times(1)).existsByNameIgnoreCase("Personal");
        verify(repository, never()).saveLoanType(any());
    }


    @Test
    void findAllLoanTypes_Success() {
        LoanType tipo1 = LoanType.builder().name("Personal").build();
        LoanType tipo2 = LoanType.builder().name("Hipotecario").build();

        when(repository.findAllLoanTypes()).thenReturn(Flux.just(tipo1, tipo2));

        StepVerifier.create(useCase.findAllLoanTypes())
                .expectNext(tipo1, tipo2)
                .verifyComplete();

        verify(repository, times(1)).findAllLoanTypes();
    }

    @Test
    void findLoanTypeById_Success() {
        LoanType tipo = LoanType.builder().name("Personal").build();
        when(repository.findLoanTypeById(1L)).thenReturn(Mono.just(tipo));

        StepVerifier.create(useCase.findLoanTypeById(1L))
                .expectNext(tipo)
                .verifyComplete();

        verify(repository, times(1)).findLoanTypeById(1L);
    }

    @Test
    void findLoanTypeById_ErrorDoesNotExist() {
        when(repository.findLoanTypeById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(useCase.findLoanTypeById(99L))
                .expectErrorMatches(throwable ->
                        throwable instanceof DomainExceptions.LoanTypeDoesNotExist &&
                                throwable.getMessage().equals("Tipo de préstamo no encontrado"))
                .verify();

        verify(repository, times(1)).findLoanTypeById(99L);
    }

}

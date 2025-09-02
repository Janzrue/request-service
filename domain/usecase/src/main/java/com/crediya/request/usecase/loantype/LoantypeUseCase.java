package com.crediya.request.usecase.loantype;

import com.crediya.request.model.loantype.LoanType;
import com.crediya.request.model.loantype.gateways.LoantypeRepository;
import com.crediya.request.usecase.exceptions.DomainExceptions;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class LoantypeUseCase {

    private final LoantypeRepository loantypeRepository;

    public Mono<LoanType> saveLoanType(LoanType loanType) {
        validate(loanType);
        return loantypeRepository.existsByNameIgnoreCase(loanType.getName())
                .flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists)) {
                        return Mono.error(new DomainExceptions.RequiredInformation("There is already a type of loan with that name"));
                    }
                    return loantypeRepository.saveLoanType(loanType);
                });
    }


    public Flux<LoanType> findAllLoanTypes() {
        return loantypeRepository.findAllLoanTypes();
    }

    // Obtener por ID
    public Mono<LoanType> findLoanTypeById(Long id) {
        return loantypeRepository.findLoanTypeById(id)
                .switchIfEmpty(Mono.error(new DomainExceptions.LoanTypeDoesNotExist("Loan type not found")));
    }

    // Validaciones de negocio
    private void validate(LoanType loanType) {
        if (loanType.getName() == null || loanType.getName().isBlank()) {
            throw new DomainExceptions.RequiredInformation("The name is mandatory");
        }

        if (loanType.getMinAmount() < 0) {
            throw new DomainExceptions.AmountOutOfRange("The minimum amount cannot be negative");
        }
        if (loanType.getMaxAmount() < loanType.getMinAmount()) {
            throw new DomainExceptions.AmountOutOfRange("The maximum amount must be >= minimum amount");
        }
        if (loanType.getInterestRate() <= 0) {
            throw new DomainExceptions.RequiredInformation("The interest rate must be > 0");
        }
        if (loanType.getAutoValidation() == null) {
            loanType.setAutoValidation(Boolean.FALSE);
        }
    }
}

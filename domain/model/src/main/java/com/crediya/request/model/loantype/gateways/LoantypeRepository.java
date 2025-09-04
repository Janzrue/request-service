package com.crediya.request.model.loantype.gateways;

import com.crediya.request.model.loantype.LoanType;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface LoantypeRepository {

    Mono<LoanType> saveLoanType(LoanType loanType);
    Mono<LoanType> findLoanTypeById(Long id);
    Flux<LoanType> findAllLoanTypes();

    Mono<Boolean> existsById(Long id);                      // Validar existencia por ID
    Mono<Boolean> existsByNameIgnoreCase(String name);      // Validar nombre único
}

package com.crediya.request.r2dbc;

import com.crediya.request.model.loantype.LoanType;
import com.crediya.request.model.loantype.gateways.LoantypeRepository;
import com.crediya.request.r2dbc.entity.LoanTypeEntity;
import com.crediya.request.r2dbc.helper.ReactiveAdapterOperations;
import com.crediya.request.r2dbc.mapper.LoanTypeMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Repository
public class LoanTypeRepositoryAdapter
        extends ReactiveAdapterOperations<LoanType, LoanTypeEntity, Long, LoanTypeReactiveRepository>
        implements LoantypeRepository {

    private static final Logger log = LoggerFactory.getLogger(LoanTypeRepositoryAdapter.class);

    private final LoanTypeMapper loanTypeMapper;
    private final LoanTypeReactiveRepository loanTypeReactiveRepository;

    protected LoanTypeRepositoryAdapter(LoanTypeReactiveRepository loanTypeReactiveRepository, LoanTypeMapper loanTypeMapper){
        super(loanTypeReactiveRepository, null, loanTypeMapper::toModel);
        this.loanTypeReactiveRepository = loanTypeReactiveRepository;
        this.loanTypeMapper = loanTypeMapper;
    }

    @Override
    public Mono<LoanType> saveLoanType(LoanType loanType) {
        log.debug("Saving loan type: {}", loanType);
        return loanTypeReactiveRepository.save(loanTypeMapper.toEntity(loanType))
                .map(loanTypeMapper::toModel)
                .doOnNext(e -> log.info("Saved loan type with Id: {}", e.getId()));
    }

    @Override
    public Mono<LoanType> findLoanTypeById(Long id) {
        log.debug("Finding loan type by Id: {}", id);
        return loanTypeReactiveRepository.findById(id)
                .map(loanTypeMapper::toModel)
                .doOnNext(e -> log.info("Found loan type: {}", e))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("No loan type found with Id: {}", id);
                    return Mono.empty();
                }));
    }

    @Override
    public Flux<LoanType> findAllLoanTypes() {
        log.debug("Finding all loan types");
        return loanTypeReactiveRepository.findAll()
                .map(loanTypeMapper::toModel)
                .doOnNext(e -> log.info("Found loan type: {}", e.getId()));
    }

    @Override
    public Mono<Boolean> existsById(Long id) {
        log.debug("Checking existence of loan type by Id: {}", id);
        return loanTypeReactiveRepository.existsById(id)
                .doOnNext(exists -> log.info("Existence check for loan type Id {}: {}", id, exists));
    }

    @Override
    public Mono<Boolean> existsByNameIgnoreCase(String name) {
        log.debug("Checking existence of loan type by name (ignore case): {}", name);
        return loanTypeReactiveRepository.existsByNameIgnoreCase(name)
                .doOnNext(exists -> log.info("Existence check for loan type name '{}': {}", name, exists));
    }
}

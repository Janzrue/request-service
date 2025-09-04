package com.crediya.request.r2dbc;

import com.crediya.request.model.constants.ApplicationConstants;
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
        log.debug(ApplicationConstants.LOG_SAVE_LOANTYPE, loanType);
        return loanTypeReactiveRepository.save(loanTypeMapper.toEntity(loanType))
                .map(loanTypeMapper::toModel)
                .doOnNext(e -> log.info(ApplicationConstants.LOG_LOANTYPE_SAVE, e.getId()));
    }

    @Override
    public Mono<LoanType> findLoanTypeById(Long id) {
        log.debug(ApplicationConstants.LOG_FOUND_BY_ID, id);
        return loanTypeReactiveRepository.findById(id)
                .map(loanTypeMapper::toModel)
                .doOnNext(e -> log.info(ApplicationConstants.LOG_LOANTYPE_FOUND, e))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn(ApplicationConstants.LOG_LOANTYPE_NO_FOUND, id);
                    return Mono.empty();
                }));
    }

    @Override
    public Flux<LoanType> findAllLoanTypes() {
        log.debug(ApplicationConstants.LOG_LIST_LOAN);
        return loanTypeReactiveRepository.findAll()
                .map(loanTypeMapper::toModel)
                .doOnNext(e -> log.info(ApplicationConstants.LOG_LOANTYPE_LIST, e.getId()));
    }

    @Override
    public Mono<Boolean> existsById(Long id) {
        log.debug(ApplicationConstants.LOG_VERIFICate_EXISTEN_BY_ID, id);
        return loanTypeReactiveRepository.existsById(id)
                .doOnNext(exists -> log.info(ApplicationConstants.LOG_EXIST_NY_ID, id, exists));
    }

    @Override
    public Mono<Boolean> existsByNameIgnoreCase(String name) {
        log.debug(ApplicationConstants.LOG_VERIFICATE_EXISTEN_BY_NAME, name);
        return loanTypeReactiveRepository.existsByNameIgnoreCase(name)
                .doOnNext(exists -> log.info(ApplicationConstants.LOG_EXIST_BY_NAME, name, exists));
    }
}

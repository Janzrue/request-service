package com.crediya.request.r2dbc;

import com.crediya.request.model.application.Application;
import com.crediya.request.model.application.gateways.ApplicationRepository;
import com.crediya.request.model.constants.ApplicationConstants;
import com.crediya.request.r2dbc.entity.ApplicationEntity;
import com.crediya.request.r2dbc.helper.ReactiveAdapterOperations;
import com.crediya.request.r2dbc.mapper.ApplicationR2dbcMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Repository
public class ApplicationRepositoryAdapter
        extends ReactiveAdapterOperations<Application, ApplicationEntity, Long, ApplicationReactiveRepository>
        implements ApplicationRepository {

    private static final Logger log = LoggerFactory.getLogger(ApplicationRepositoryAdapter.class);

    private final ApplicationR2dbcMapper applicationMapper;
    private final ApplicationReactiveRepository applicationReactiveRepository;
    private final TransactionalOperator transactionalOperator;

    protected ApplicationRepositoryAdapter(ApplicationReactiveRepository applicationReactiveRepository, ApplicationR2dbcMapper applicationMapper, TransactionalOperator transactionalOperator){
        super(applicationReactiveRepository, null, applicationMapper::toModel);
        this.applicationReactiveRepository = applicationReactiveRepository;
        this.applicationMapper = applicationMapper;
        this.transactionalOperator = transactionalOperator;
    }


    @Override
    public Mono<Application> saveApplication(Application application) {
        log.debug(ApplicationConstants.LOG_SAVE_APPLICATION, application);
        return Mono.defer(() -> applicationReactiveRepository
                .save(applicationMapper.toEntity(application))  // Dominio -> Entidad
                .map(applicationMapper::toModel))               // Entidad -> Dominio
                .as(transactionalOperator::transactional)       // Aplica transacción reactiva
                .doOnNext(s -> log.info(ApplicationConstants.LOG_APPLICATION_SAVE, s.getId()));
    }

    @Override
    public Flux<Application> findAllApplications() {
        log.debug(ApplicationConstants.LOG_LIST_ALL);
        return applicationReactiveRepository.findAll()
                .map(applicationMapper::toModel)
                .doOnNext(s -> log.info(ApplicationConstants.LOG_APPLICATION_LIST, s.getId()));
    }

    @Override
    public Mono<Application> findApplicationById(Long id) {
        log.debug(ApplicationConstants.LOG_FOUND_BY_ID, id);
        return applicationReactiveRepository.findById(id)
                .map(applicationMapper::toModel)
                .doOnNext(s -> log.info(ApplicationConstants.LOG_APPLICATION_FOUND, s))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn(ApplicationConstants.LOG_APPLICATION_NOT_FOUND, id);
                    return Mono.empty();
                }));
    }

    @Override
    public Mono<Void> deleteApplicationById(Long id) {
        log.debug(ApplicationConstants.LOG_DELETE_BY_ID, id);
        return applicationReactiveRepository.deleteById(id)
                .as(transactionalOperator::transactional)
                .doOnSuccess(v -> log.info(ApplicationConstants.LOG_APPLICATION_DELETED, id));
    }

    @Override
    public Flux<Application> findApplicationsByStatePaged(Long idStatus, long offset, int limit) {
        return applicationReactiveRepository.findByIdStatusPaged(idStatus, offset, limit)
                .map(applicationMapper::toModel)
                .doOnNext(s -> log.info(ApplicationConstants.LOG_APPLICATION_FOR_REVIEW, s.getId()));
    }

    @Override
    public Mono<Long> countApplicationsByState(Long idStatus) {
        return applicationReactiveRepository.countByIdStatus(idStatus);
    }
}
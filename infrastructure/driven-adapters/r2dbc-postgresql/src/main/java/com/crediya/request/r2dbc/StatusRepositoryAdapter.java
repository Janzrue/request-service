package com.crediya.request.r2dbc;

import com.crediya.request.model.status.Status;
import com.crediya.request.model.status.gateways.StatusRepository;
import com.crediya.request.r2dbc.entity.StatusEntity;
import com.crediya.request.r2dbc.helper.ReactiveAdapterOperations;
import com.crediya.request.r2dbc.mapper.StatusMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Repository
public class StatusRepositoryAdapter
        extends ReactiveAdapterOperations<Status, StatusEntity, Long, StatusReactiveRepository>
        implements StatusRepository {

    private static final Logger log = LoggerFactory.getLogger(StatusRepositoryAdapter.class);

    private final StatusMapper statusMapper;
    private final StatusReactiveRepository statusReactiveRepository;

    protected StatusRepositoryAdapter(StatusReactiveRepository statusReactiveRepository, StatusMapper statusMapper){
        super(statusReactiveRepository, null, statusMapper::toModel);
        this.statusReactiveRepository = statusReactiveRepository;
        this.statusMapper = statusMapper;
    }

    @Override
    public Mono<Status> saveStatus(Status status) {
        log.debug("Saving status: {}", status);
        return statusReactiveRepository.save(statusMapper.toEntity(status))
                .map(statusMapper::toModel)
                .doOnNext(e -> log.info("Saved status with Id: {}", e.getId()));
    }

    @Override
    public Flux<Status> findAllStatuses() {
        log.debug("Finding all statuses");
        return statusReactiveRepository.findAll()
                .map(statusMapper::toModel)
                .doOnNext(e -> log.info("Found status with Id: {}", e.getId()));
    }

    @Override
    public Mono<Status> findStatusById(Long id) {
        log.debug("Finding status by Id: {}", id);
        return statusReactiveRepository.findById(id)
                .map(statusMapper::toModel)
                .doOnNext(e -> log.info("Found status: {}", e))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("No status found with Id: {}", id);
                    return Mono.empty();
                }));
    }
}

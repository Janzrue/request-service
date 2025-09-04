package com.crediya.request.api;

import com.crediya.request.model.loantype.LoanType;
import com.crediya.request.usecase.loantype.LoantypeUseCase;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.ErrorResponse;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;


@Component
@RequiredArgsConstructor
public class LoanTypeHandler {

    private static final Logger log = LoggerFactory.getLogger(LoanTypeHandler.class);

    public static final String RUTA_TIPO_PRESTAMO = "/api/v1/loanTypes";

    private  final LoantypeUseCase loantypeUseCase;

    public Mono<ServerResponse> listenSaveLoanType(ServerRequest request) {
        log.info("Saving loan type: {}", request);
        return request.bodyToMono(LoanType.class)
                .doOnNext(tp -> log.info("Body received: {}", tp))
                .flatMap(loantypeUseCase::saveLoanType)
                .flatMap(saved -> {
                    log.info("Loan type created: {}", saved);
                    return ServerResponse.ok()
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(saved);
                })
                .onErrorResume(IllegalArgumentException.class, e -> {
                    log.error("Error creating loan type: {}", e.getMessage());
                    return ServerResponse.badRequest()
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(new ErrorResponse(e.getMessage()));
                });
    }

    public Mono<ServerResponse> listenFindAllLoanTypes(ServerRequest request) {
        log.info("Finding all loan types");
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(loantypeUseCase.findAllLoanTypes()
                                .doOnNext(tp -> log.info("Found loan type: {}", tp.getId()))
                        , LoanType.class);
    }

    public Mono<ServerResponse> listenFindLoanTypeById(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        log.info("Finding loan type by Id: {}", id);

        return loantypeUseCase.findLoanTypeById(id)
                .flatMap(tp -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(tp))
                .onErrorResume(IllegalArgumentException.class, e ->
                {
                    log.error("Error finding loan type: {}", e.getMessage());
                    return ServerResponse.badRequest()
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(new ErrorResponse(e.getMessage()));
                });
    }

    private record ErrorResponse(String message) {}
}

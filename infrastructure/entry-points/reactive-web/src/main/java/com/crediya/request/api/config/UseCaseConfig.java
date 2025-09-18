package com.crediya.request.api.config;

import com.crediya.request.model.application.gateways.ApplicationRepository;
import com.crediya.request.model.applicationdecisionevent.gateways.DecisionPublisher;
import com.crediya.request.model.loantype.gateways.LoantypeRepository;
import com.crediya.request.model.user.gateways.UserRepository;
import com.crediya.request.usecase.application.ApplicationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Expone los casos de uso como beans de Spring.
 */
@Configuration
@RequiredArgsConstructor
public class UseCaseConfig {

    private final ApplicationRepository applicationRepository;
    private final LoantypeRepository loanTypeRepository;
    private final UserRepository userRepository;
    private final DecisionPublisher decisionPublisher;

    @Bean
    public ApplicationUseCase applicationUseCase() {
        // Construye el use case con sus dependencias de dominio/infra
        return new ApplicationUseCase(applicationRepository, loanTypeRepository, userRepository, decisionPublisher);
    }
}

package com.crediya.request.r2dbc.mapper;

import com.crediya.request.model.application.Application;
import com.crediya.request.r2dbc.entity.ApplicationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

/**
 * Mapper de MapStruct para convertir entre:
 * - UserEntity (persistencia, tabla usuarios)
 * - User (modelo de dominio)
 */

@Mapper(componentModel = "spring", implementationName = "ApplicationR2dbcMapperImpl")
public interface ApplicationR2dbcMapper {

    // Convierte ApplicationEntity -> User (dominio)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "idLoanType", source = "idLoanType")
    @Mapping(target = "idStatus", source = "idStatus")
    Application toModel(ApplicationEntity entity);

    // Convierte User -> UserEntity (persistencia)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "idLoanType", source = "idLoanType")
    @Mapping(target = "idStatus", source = "idStatus")
    ApplicationEntity toEntity(Application application);

    // Conversión opcional Long <-> BigDecimal
    default BigDecimal map(Long value) {
        return value != null ? BigDecimal.valueOf(value) : null;
    }

    default Long map(BigDecimal value) {
        return value != null ? value.longValue() : null;
    }
}

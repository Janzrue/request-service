package com.crediya.request.api.mapper;

import com.crediya.request.api.dto.ApplicationDTO;
import com.crediya.request.model.application.Application;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ApplicationApiMapper {

    @Mapping(target = "id", ignore = true)// Generado por la BD
    @Mapping(target = "idLoanType", expression = "java(dto.getIdLoanType() != null ? Long.valueOf(dto.getIdLoanType()) : null)")
    @Mapping(target = "idStatus", expression = "java(dto.getIdStatus() != null ? Long.valueOf(dto.getIdStatus()) : null)")
    Application toDomain(ApplicationDTO dto);

    @Mapping(target = "idLoanType", expression = "java(application.getIdLoanType() != null ? Long.valueOf(application.getIdLoanType()) : null)")
    @Mapping(target = "idStatus", expression = "java(application.getIdStatus() != null ? Long.valueOf(application.getIdStatus()) : null)")
    ApplicationDTO toDTO(Application application);
}

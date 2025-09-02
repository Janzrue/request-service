package com.crediya.request.r2dbc.mapper;

import com.crediya.request.model.status.Status;
import com.crediya.request.r2dbc.entity.StatusEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", implementationName = "StatusMapperImpl")
public interface StatusMapper {

    StatusEntity toEntity(Status status);

    Status toModel(StatusEntity statusEntity);


}

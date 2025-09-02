package com.crediya.request.r2dbc.mapper;

import com.crediya.request.model.loantype.LoanType;
import com.crediya.request.model.status.Status;
import com.crediya.request.r2dbc.entity.LoanTypeEntity;
import com.crediya.request.r2dbc.entity.StatusEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", implementationName = "LoanTypeMapperImpl")
public interface LoanTypeMapper {


    LoanTypeEntity toEntity(LoanType entity);
    LoanType toModel(LoanTypeEntity model);


}

package com.crediya.request.api.mapper;

import com.crediya.request.api.dto.ApplicationDTO;
import com.crediya.request.model.application.Application;
import com.crediya.request.model.enums.StateCode;
import com.crediya.request.model.loantype.LoanType;
import com.crediya.request.model.user.User;
import org.mapstruct.Mapping;


public class ApplicationMapper {

    public static ApplicationDTO toResponse(Application application, User user, LoanType loanType) {

        return ApplicationDTO.builder()
                .id(application.getId())
                .amount(application.getAmount())
                .termInMonths(application.getTermInMonths())
                .userEmail(application.getUserEmail())
                .userName(user.getName() + " " + user.getLastName())
                .loanType(loanType.getName())
                .interestRate(loanType.getInterestRate())
                .stateApplication(StateCode.fromId(application.getIdStatus()).name())
                .baseSalary(user.getBaseSalary())
                .build();
    }
}

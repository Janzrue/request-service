package com.crediya.request.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationDTO {

    private Long id;
    private Integer amount;
    private Integer termInMonths;
    private String userEmail;
    private String userName;

    private String loanType;      // nombre tipo préstamo
    private Double interestRate;   // tasa de interés
    private String stateApplication;   // nombre del estado
    private Integer baseSalary;   // salario del usuario (micro usuarios)
    private Integer TotalMonthlyDebtApprovedRequests; // deuda total
}

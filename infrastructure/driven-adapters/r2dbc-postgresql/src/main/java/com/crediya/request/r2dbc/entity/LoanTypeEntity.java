package com.crediya.request.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table(name = "loan_types")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class LoanTypeEntity {

    @Id
    private Long id;
    private String name;
    private int minAmount;
    private int maxAmount;
    private double interestRate;
    private Boolean autoValidation;
}

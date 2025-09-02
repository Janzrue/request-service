package com.crediya.request.api.dto;

import lombok.Data;

@Data
public class LoanTypeDTO {
    private Long id;
    private String name;
    private int minAmount;
    private int maxAmount;
    private double interestRate;
    private Boolean autoValidation;
}

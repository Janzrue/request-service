package com.crediya.request.model.loantype;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)

public class LoanType {
    private Long id;
    private String name;
    private int minAmount;
    private int maxAmount;
    private double interestRate;
    private Boolean autoValidation;
}

package com.crediya.request.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationDTO {

    private Long id;
    private Integer amount;
    private Integer termInMonths;
    private String userEmail;
    private Long idLoanType;

    @NotNull(message = "idStatus is mandatory ")
    @Min(value = 1, message = "idStatus must be greater than 0.")
    private Long idStatus;
}

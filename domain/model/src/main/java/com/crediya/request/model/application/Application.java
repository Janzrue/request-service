package com.crediya.request.model.application;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Application {

    private Long id;
    private Integer amount;
    private Integer termInMonths;
    private String userEmail;

    private Long idUser;
    private Long idLoanType;
    private Long idStatus;

}

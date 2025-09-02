package com.crediya.request.r2dbc.entity;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table(name = "applications")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ApplicationEntity {

    @Id
    private Long id;
    private Integer amount;
    @Column(name = "term_in_months")
    private Integer termInMonths;
    @Column(name = "user_email")
    private String userEmail;

    @Column(name = "id_loan_type")
    private Long idLoanType;

    @Column(name = "id_status")
    private Long idStatus;

    @Column(name = "id_user")
    private Long idUser;
}

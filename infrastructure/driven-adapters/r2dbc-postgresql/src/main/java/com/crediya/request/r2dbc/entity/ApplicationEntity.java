package com.crediya.request.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.data.relational.core.mapping.Column;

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
    @Column("term_in_months")
    private Integer termInMonths;
    @Column("user_email")
    private String userEmail;

    @Column("id_loan_type")
    private Long idLoanType;

    @Column("id_status")
    private Long idStatus;

    @Column("id_user")
    private Long idUser;
}

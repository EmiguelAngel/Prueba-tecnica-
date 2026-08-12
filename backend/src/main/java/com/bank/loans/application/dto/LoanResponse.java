package com.bank.loans.application.dto;

import com.bank.loans.domain.model.Loan;
import com.bank.loans.domain.model.LoanStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private BigDecimal amount;
    private Integer termMonths;
    private LoanStatus status;
    private Long userId;
    private String userEmail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static LoanResponse fromDomain(Loan loan) {
        return LoanResponse.builder()
                .id(loan.getId())
                .amount(loan.getAmount())
                .termMonths(loan.getTermMonths())
                .status(loan.getStatus())
                .userId(loan.getUserId())
                .userEmail(loan.getUserEmail())
                .createdAt(loan.getCreatedAt())
                .updatedAt(loan.getUpdatedAt())
                .build();
    }
}

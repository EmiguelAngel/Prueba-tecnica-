package com.bank.loans.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Loan {

    private Long id;
    private BigDecimal amount;
    private Integer termMonths;
    private LoanStatus status;
    private Long userId;
    private String userEmail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public void approve() {
        if (!status.isPending()) {
            throw new IllegalStateException(
                    "Solo se pueden aprobar préstamos en estado pendiente. Estado actual: " + status);
        }
        this.status = LoanStatus.APROBADO;
        this.updatedAt = LocalDateTime.now();
    }

    public void reject() {
        if (!status.isPending()) {
            throw new IllegalStateException(
                    "Solo se pueden rechazar préstamos en estado pendiente. Estado actual: " + status);
        }
        this.status = LoanStatus.RECHAZADO;
        this.updatedAt = LocalDateTime.now();
    }

    public static Loan createRequest(BigDecimal amount, Integer termMonths, Long userId, String userEmail) {
        validateAmount(amount);
        validateTerm(termMonths);

        LocalDateTime now = LocalDateTime.now();
        return Loan.builder()
                .amount(amount)
                .termMonths(termMonths)
                .status(LoanStatus.PENDIENTE)
                .userId(userId)
                .userEmail(userEmail)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private static void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }
        if (amount.compareTo(new BigDecimal("1000000")) > 0) {
            throw new IllegalArgumentException("El monto no puede superar $1.000.000");
        }
    }

    private static void validateTerm(Integer termMonths) {
        if (termMonths == null || termMonths < 1) {
            throw new IllegalArgumentException("El plazo debe ser al menos 1 mes");
        }
        if (termMonths > 360) {
            throw new IllegalArgumentException("El plazo no puede superar 360 meses");
        }
    }
}

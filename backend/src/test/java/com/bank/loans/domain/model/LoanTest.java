package com.bank.loans.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoanTest {

    @Test
    void crearPrestamoValido() {
        Loan loan = Loan.createRequest(new BigDecimal("1500"), 12, 1L, "user@test.com");

        assertEquals(new BigDecimal("1500"), loan.getAmount());
        assertEquals(LoanStatus.PENDIENTE, loan.getStatus());
    }

    @Test
    void montoInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> Loan.createRequest(BigDecimal.ZERO, 12, 1L, "user@test.com"));
    }

    @Test
    void aprobarPrestamoPendiente() {
        Loan loan = Loan.createRequest(new BigDecimal("1000"), 12, 1L, "user@test.com");
        loan.approve();
        assertEquals(LoanStatus.APROBADO, loan.getStatus());
    }

    @Test
    void noAprobarDosVeces() {
        Loan loan = Loan.createRequest(new BigDecimal("1000"), 12, 1L, "user@test.com");
        loan.approve();
        assertThrows(IllegalStateException.class, loan::approve);
    }

    @Test
    void rechazarPrestamoPendiente() {
        Loan loan = Loan.createRequest(new BigDecimal("1000"), 12, 1L, "user@test.com");
        loan.reject();
        assertEquals(LoanStatus.RECHAZADO, loan.getStatus());
    }
}

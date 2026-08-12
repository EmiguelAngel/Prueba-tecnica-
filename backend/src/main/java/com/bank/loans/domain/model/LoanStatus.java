package com.bank.loans.domain.model;

public enum LoanStatus {
    PENDIENTE,
    APROBADO,
    RECHAZADO;

    public boolean isPending() {
        return this == PENDIENTE;
    }

    public boolean isFinal() {
        return this == APROBADO || this == RECHAZADO;
    }
}

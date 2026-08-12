package com.bank.loans.application.port.out;

public interface TokenProviderPort {

    String generateToken(String email, String role);
}

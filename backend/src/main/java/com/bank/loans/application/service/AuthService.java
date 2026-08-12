package com.bank.loans.application.service;

import com.bank.loans.application.dto.AuthResponse;
import com.bank.loans.application.dto.RequestDtos.LoginRequest;
import com.bank.loans.application.port.out.TokenProviderPort;
import com.bank.loans.domain.exception.BusinessRuleException;
import com.bank.loans.domain.model.User;
import com.bank.loans.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final TokenProviderPort tokenProvider;
    private final UserRepositoryPort userRepository;

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new BusinessRuleException("Credenciales inválidas"));

        String token = tokenProvider.generateToken(user.getEmail(), user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .build();
    }
}

package com.bank.loans.infrastructure.config;

import com.bank.loans.domain.model.Loan;
import com.bank.loans.domain.model.Role;
import com.bank.loans.domain.model.User;
import com.bank.loans.domain.port.out.LoanRepositoryPort;
import com.bank.loans.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepositoryPort userRepository;
    private final LoanRepositoryPort loanRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("usuario@test.com").isPresent()) {
            return;
        }

        log.info("Cargando datos de prueba");

        User user = userRepository.save(User.builder()
                .email("usuario@test.com")
                .password(passwordEncoder.encode("123"))
                .firstName("Usuario")
                .lastName("Demo")
                .role(Role.USER)
                .build());

        userRepository.save(User.builder()
                .email("admin@test.com")
                .password(passwordEncoder.encode("123"))
                .firstName("Admin")
                .lastName("Admin")
                .role(Role.ADMIN)
                .build());

        loanRepository.save(Loan.createRequest(new BigDecimal("1000"), 12, user.getId(), user.getEmail()));

        Loan approvedLoan = Loan.createRequest(new BigDecimal("2000"), 24, user.getId(), user.getEmail());
        approvedLoan.approve();
        loanRepository.save(approvedLoan);

        loanRepository.save(Loan.createRequest(new BigDecimal("30000"), 36, user.getId(), user.getEmail()));

        Loan rejectedLoan = Loan.createRequest(new BigDecimal("500"), 6, user.getId(), user.getEmail());
        rejectedLoan.reject();
        loanRepository.save(rejectedLoan);
    }
}

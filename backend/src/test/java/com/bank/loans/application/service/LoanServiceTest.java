package com.bank.loans.application.service;

import com.bank.loans.application.dto.LoanResponse;
import com.bank.loans.application.dto.RequestDtos.CreateLoanRequest;
import com.bank.loans.domain.exception.BusinessRuleException;
import com.bank.loans.domain.exception.UnauthorizedAccessException;
import com.bank.loans.domain.model.Loan;
import com.bank.loans.domain.model.LoanStatus;
import com.bank.loans.domain.model.Role;
import com.bank.loans.domain.model.User;
import com.bank.loans.domain.port.out.LoanRepositoryPort;
import com.bank.loans.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepositoryPort loanRepository;

    @Mock
    private UserRepositoryPort userRepository;

    @InjectMocks
    private LoanService loanService;

    private User user;
    private Loan pendingLoan;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("usuario@test.com")
                .firstName("Usuario")
                .lastName("Demo")
                .role(Role.USER)
                .build();

        pendingLoan = Loan.builder()
                .id(10L)
                .amount(new BigDecimal("1000"))
                .termMonths(12)
                .status(LoanStatus.PENDIENTE)
                .userId(1L)
                .userEmail("usuario@test.com")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void crearPrestamo() {
        CreateLoanRequest request = new CreateLoanRequest(new BigDecimal("5000"), 24);

        when(userRepository.findByEmail("usuario@test.com")).thenReturn(Optional.of(user));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> {
            Loan loan = inv.getArgument(0);
            loan.setId(99L);
            return loan;
        });

        LoanResponse response = loanService.create(request, "usuario@test.com");

        assertEquals(new BigDecimal("5000"), response.getAmount());
        assertEquals(LoanStatus.PENDIENTE, response.getStatus());
    }

    @Test
    void aprobarPrestamoPendiente() {
        when(loanRepository.findById(10L)).thenReturn(Optional.of(pendingLoan));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.approve(10L);

        assertEquals(LoanStatus.APROBADO, response.getStatus());
    }

    @Test
    void noAprobarPrestamoYaProcesado() {
        pendingLoan.approve();
        when(loanRepository.findById(10L)).thenReturn(Optional.of(pendingLoan));

        assertThrows(BusinessRuleException.class, () -> loanService.approve(10L));
    }

    @Test
    void usuarioNoVePrestamosDeOtros() {
        when(loanRepository.findById(10L)).thenReturn(Optional.of(pendingLoan));

        assertThrows(UnauthorizedAccessException.class,
                () -> loanService.findByIdForUser(10L, "otro@test.com", Role.USER));
    }

    @Test
    void adminVeTodosLosPrestamos() {
        when(loanRepository.findAll()).thenReturn(List.of(pendingLoan));

        List<LoanResponse> loans = loanService.findAllForUser("admin@test.com", Role.ADMIN);

        assertEquals(1, loans.size());
    }
}

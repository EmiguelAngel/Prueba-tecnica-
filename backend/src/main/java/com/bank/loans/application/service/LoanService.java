package com.bank.loans.application.service;

import com.bank.loans.application.dto.LoanResponse;
import com.bank.loans.application.dto.RequestDtos.CreateLoanRequest;
import com.bank.loans.application.dto.RequestDtos.UpdateLoanRequest;
import com.bank.loans.domain.exception.BusinessRuleException;
import com.bank.loans.domain.exception.ResourceNotFoundException;
import com.bank.loans.domain.exception.UnauthorizedAccessException;
import com.bank.loans.domain.model.Loan;
import com.bank.loans.domain.model.LoanStatus;
import com.bank.loans.domain.model.Role;
import com.bank.loans.domain.model.User;
import com.bank.loans.domain.port.out.LoanRepositoryPort;
import com.bank.loans.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoanService {

    private final LoanRepositoryPort loanRepository;
    private final UserRepositoryPort userRepository;

    public List<LoanResponse> findAllForUser(String email, Role role) {
        if (role == Role.ADMIN) {
            return loanRepository.findAll().stream()
                    .map(LoanResponse::fromDomain)
                    .toList();
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return loanRepository.findByUserId(user.getId()).stream()
                .map(LoanResponse::fromDomain)
                .toList();
    }

    @Cacheable(value = "loanStatus", key = "#id")
    public LoanResponse findById(Long id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Préstamo", id));
        return LoanResponse.fromDomain(loan);
    }

    public LoanResponse findByIdForUser(Long id, String email, Role role) {
        LoanResponse loan = findById(id);
        if (role != Role.ADMIN && !loan.getUserEmail().equals(email)) {
            throw new UnauthorizedAccessException("No tiene permiso para ver este préstamo");
        }
        return loan;
    }

    public Mono<LoanResponse> findStatusReactive(Long id, String email, Role role) {
        return Mono.fromCallable(() -> findByIdForUser(id, email, role));
    }

    @Transactional
    @CacheEvict(value = "loanStatus", allEntries = true)
    public LoanResponse create(CreateLoanRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        try {
            Loan loan = Loan.createRequest(request.getAmount(), request.getTermMonths(),
                    user.getId(), user.getEmail());
            return LoanResponse.fromDomain(loanRepository.save(loan));
        } catch (IllegalArgumentException ex) {
            throw new BusinessRuleException(ex.getMessage());
        }
    }

    @Transactional
    @CacheEvict(value = "loanStatus", allEntries = true)
    public LoanResponse update(Long id, UpdateLoanRequest request) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Préstamo", id));

        if (loan.getStatus().isFinal()) {
            throw new BusinessRuleException("No se puede modificar un préstamo en estado final: " + loan.getStatus());
        }

        if (request.getAmount() != null) {
            loan.setAmount(request.getAmount());
        }
        if (request.getTermMonths() != null) {
            loan.setTermMonths(request.getTermMonths());
        }

        return LoanResponse.fromDomain(loanRepository.save(loan));
    }

    @Transactional
    @CacheEvict(value = "loanStatus", allEntries = true)
    public LoanResponse approve(Long id) {
        return changeStatus(id, LoanStatus.APROBADO);
    }

    @Transactional
    @CacheEvict(value = "loanStatus", allEntries = true)
    public LoanResponse reject(Long id) {
        return changeStatus(id, LoanStatus.RECHAZADO);
    }

    @Transactional
    @CacheEvict(value = "loanStatus", allEntries = true)
    public void delete(Long id) {
        if (loanRepository.findById(id).isEmpty()) {
            throw new ResourceNotFoundException("Préstamo", id);
        }
        loanRepository.deleteById(id);
    }

    private LoanResponse changeStatus(Long id, LoanStatus targetStatus) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Préstamo", id));

        try {
            if (targetStatus == LoanStatus.APROBADO) {
                loan.approve();
            } else if (targetStatus == LoanStatus.RECHAZADO) {
                loan.reject();
            } else {
                throw new BusinessRuleException("Estado destino no válido para esta operación");
            }
        } catch (IllegalStateException ex) {
            throw new BusinessRuleException(ex.getMessage());
        }

        return LoanResponse.fromDomain(loanRepository.save(loan));
    }
}

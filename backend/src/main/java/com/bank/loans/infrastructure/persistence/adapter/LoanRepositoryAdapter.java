package com.bank.loans.infrastructure.persistence.adapter;

import com.bank.loans.domain.model.Loan;
import com.bank.loans.domain.port.out.LoanRepositoryPort;
import com.bank.loans.infrastructure.persistence.entity.UserEntity;
import com.bank.loans.infrastructure.persistence.mapper.PersistenceMapper;
import com.bank.loans.infrastructure.persistence.repository.JpaLoanRepository;
import com.bank.loans.infrastructure.persistence.repository.JpaUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LoanRepositoryAdapter implements LoanRepositoryPort {

    private final JpaLoanRepository jpaLoanRepository;
    private final JpaUserRepository jpaUserRepository;

    @Override
    public Loan save(Loan loan) {
        UserEntity userEntity = jpaUserRepository.findById(loan.getUserId())
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado para el préstamo"));
        return PersistenceMapper.toDomain(
                jpaLoanRepository.save(PersistenceMapper.toEntity(loan, userEntity)));
    }

    @Override
    public Optional<Loan> findById(Long id) {
        return jpaLoanRepository.findById(id).map(PersistenceMapper::toDomain);
    }

    @Override
    public List<Loan> findByUserId(Long userId) {
        return jpaLoanRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Loan> findAll() {
        return jpaLoanRepository.findAll().stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaLoanRepository.deleteById(id);
    }
}

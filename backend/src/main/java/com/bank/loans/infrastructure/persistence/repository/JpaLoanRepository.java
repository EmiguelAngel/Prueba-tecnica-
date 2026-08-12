package com.bank.loans.infrastructure.persistence.repository;

import com.bank.loans.infrastructure.persistence.entity.LoanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaLoanRepository extends JpaRepository<LoanEntity, Long> {

    List<LoanEntity> findByUserIdOrderByCreatedAtDesc(Long userId);
}

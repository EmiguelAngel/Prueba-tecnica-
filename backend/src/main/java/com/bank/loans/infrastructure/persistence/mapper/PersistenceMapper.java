package com.bank.loans.infrastructure.persistence.mapper;

import com.bank.loans.domain.model.Loan;
import com.bank.loans.domain.model.User;
import com.bank.loans.infrastructure.persistence.entity.LoanEntity;
import com.bank.loans.infrastructure.persistence.entity.UserEntity;

public final class PersistenceMapper {

    private PersistenceMapper() {
    }

    public static User toDomain(UserEntity entity) {
        return User.builder()
                .id(entity.getId())
                .email(entity.getEmail())
                .password(entity.getPassword())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .role(entity.getRole())
                .build();
    }

    public static UserEntity toEntity(User domain) {
        return UserEntity.builder()
                .id(domain.getId())
                .email(domain.getEmail())
                .password(domain.getPassword())
                .firstName(domain.getFirstName())
                .lastName(domain.getLastName())
                .role(domain.getRole())
                .build();
    }

    public static Loan toDomain(LoanEntity entity) {
        return Loan.builder()
                .id(entity.getId())
                .amount(entity.getAmount())
                .termMonths(entity.getTermMonths())
                .status(entity.getStatus())
                .userId(entity.getUser().getId())
                .userEmail(entity.getUser().getEmail())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public static LoanEntity toEntity(Loan domain, UserEntity userEntity) {
        return LoanEntity.builder()
                .id(domain.getId())
                .amount(domain.getAmount())
                .termMonths(domain.getTermMonths())
                .status(domain.getStatus())
                .user(userEntity)
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}

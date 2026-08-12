package com.bank.loans.infrastructure.web.controller;

import com.bank.loans.application.dto.LoanResponse;
import com.bank.loans.application.dto.RequestDtos.CreateLoanRequest;
import com.bank.loans.application.dto.RequestDtos.UpdateLoanRequest;
import com.bank.loans.application.service.LoanService;
import com.bank.loans.infrastructure.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;
    private final SecurityUtils securityUtils;

    @GetMapping
    public ResponseEntity<List<LoanResponse>> findAll() {
        return ResponseEntity.ok(loanService.findAllForUser(
                securityUtils.getCurrentUserEmail(),
                securityUtils.getCurrentUserRole()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoanResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.findByIdForUser(
                id,
                securityUtils.getCurrentUserEmail(),
                securityUtils.getCurrentUserRole()));
    }

    @GetMapping("/{id}/status")
    public Mono<LoanResponse> findStatusReactive(@PathVariable Long id) {
        return loanService.findStatusReactive(
                id,
                securityUtils.getCurrentUserEmail(),
                securityUtils.getCurrentUserRole());
    }

    @PostMapping
    public ResponseEntity<LoanResponse> create(@Valid @RequestBody CreateLoanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                loanService.create(request, securityUtils.getCurrentUserEmail()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LoanResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody UpdateLoanRequest request) {
        return ResponseEntity.ok(loanService.update(id, request));
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<LoanResponse> approve(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.approve(id));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<LoanResponse> reject(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.reject(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        loanService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

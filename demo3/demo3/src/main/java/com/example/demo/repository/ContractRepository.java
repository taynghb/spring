package com.example.demo.repository;

import com.example.demo.model.Contract;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface ContractRepository extends JpaRepository<Contract, Integer> {
    Page<Contract> findByKeyInterest(Integer keyInterest, Pageable pageable);
    Page<Contract> findByTerm(Integer term, Pageable pageable);
    Page<Contract> findByAmount(BigDecimal amount, Pageable pageable);
    Page<Contract> findByAmountGreaterThan(BigDecimal amount, Pageable pageable);
    Page<Contract> findByAmountLessThan(BigDecimal amount, Pageable pageable);
    Page<Contract> findByKeyInterestAndTerm(Integer keyInterest, Integer term, Pageable pageable);
    Page<Contract> findByAmountBetween(BigDecimal minAmount, BigDecimal maxAmount, Pageable pageable);
}
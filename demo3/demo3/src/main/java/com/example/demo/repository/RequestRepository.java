package com.example.demo.repository;


import com.example.demo.model.Request;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface RequestRepository extends JpaRepository<Request, Integer> {
    Page<Request> findByClientId(Integer clientId, Pageable pageable);
    Page<Request> findByEmployeId(Integer employeId, Pageable pageable);
    Page<Request> findByContractId(Integer contractId, Pageable pageable);
    List<Request> findByDebtGreaterThan(BigDecimal debt);}
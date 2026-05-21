package com.example.demo.service;

import com.example.demo.model.Contract;
import com.example.demo.repository.ContractRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class ContractService {

    @Autowired
    private ContractRepository contractRepository;

    public Page<Contract> findAll(Pageable pageable) {
        return contractRepository.findAll(pageable);
    }

    public Optional<Contract> findById(Integer id) {
        return contractRepository.findById(id);
    }

    public Contract save(Contract contract) {
        return contractRepository.save(contract);
    }

    public void deleteById(Integer id) {
        contractRepository.deleteById(id);
    }

    public Page<Contract> searchByKeyInterest(Integer keyInterest, Pageable pageable) {
        if (keyInterest != null) {
            return contractRepository.findByKeyInterest(keyInterest, pageable);
        }
        return contractRepository.findAll(pageable);
    }

    public Page<Contract> searchByTerm(Integer term, Pageable pageable) {
        if (term != null) {
            return contractRepository.findByTerm(term, pageable);
        }
        return contractRepository.findAll(pageable);
    }

    public Page<Contract> searchByAmount(BigDecimal amount, Pageable pageable) {
        if (amount != null) {
            return contractRepository.findByAmount(amount, pageable);
        }
        return contractRepository.findAll(pageable);
    }

    public Page<Contract> searchByKeyInterestAndTerm(Integer keyInterest, Integer term, Pageable pageable) {
        if (keyInterest != null && term != null) {
            return contractRepository.findByKeyInterestAndTerm(keyInterest, term, pageable);
        } else if (keyInterest != null) {
            return contractRepository.findByKeyInterest(keyInterest, pageable);
        } else if (term != null) {
            return contractRepository.findByTerm(term, pageable);
        }
        return contractRepository.findAll(pageable);
    }

    public Page<Contract> searchByAmountRange(BigDecimal minAmount, BigDecimal maxAmount, Pageable pageable) {
        if (minAmount != null && maxAmount != null) {
            return contractRepository.findByAmountBetween(minAmount, maxAmount, pageable);
        } else if (minAmount != null) {
            return contractRepository.findByAmountGreaterThan(minAmount, pageable);
        } else if (maxAmount != null) {
            return contractRepository.findByAmountLessThan(maxAmount, pageable);
        }
        return contractRepository.findAll(pageable);
    }
}
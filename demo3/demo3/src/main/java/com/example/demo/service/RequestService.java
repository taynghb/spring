package com.example.demo.service;


import com.example.demo.model.Request;
import com.example.demo.repository.RequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class RequestService {

    @Autowired
    private RequestRepository requestRepository;

    public List<Request> getAllRequests() {
        return requestRepository.findAll();
    }

    public Page<Request> getAllRequests(Pageable pageable) {
        return requestRepository.findAll(pageable);
    }

    public Optional<Request> getRequestById(Integer id) {
        return requestRepository.findById(id);
    }

    public Page<Request> getRequestsByClientId(Integer clientId, Pageable pageable) {
        return requestRepository.findByClientId(clientId, pageable);
    }

    public Page<Request> getRequestsByEmployeId(Integer employeId, Pageable pageable) {
        return requestRepository.findByEmployeId(employeId, pageable);
    }

    public Page<Request> getRequestsByContractId(Integer contractId, Pageable pageable) {
        return requestRepository.findByContractId(contractId, pageable);
    }

    public List<Request> getRequestsByDebtGreaterThan(BigDecimal debt) {
        return requestRepository.findByDebtGreaterThan(debt);
    }

    public Request createRequest(Request request) {
        return requestRepository.save(request);
    }

    public Request updateRequest(Integer id, Request request) {
        request.setId(id);
        return requestRepository.save(request);
    }

    public void deleteRequest(Integer id) {
        requestRepository.deleteById(id);
    }
}
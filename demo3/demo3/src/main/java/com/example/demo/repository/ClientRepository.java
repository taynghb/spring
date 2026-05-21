package com.example.demo.repository;

import com.example.demo.model.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Integer> {
    Page<Client> findByFullNameContainingIgnoreCase(String fullName, Pageable pageable);
    Page<Client> findByPhoneNumberContainingIgnoreCase(String phoneNumber, Pageable pageable);
    Page<Client> findByFullNameContainingIgnoreCaseAndPhoneNumberContainingIgnoreCase(
            String fullName,
            String phoneNumber,
            Pageable pageable
    );
}
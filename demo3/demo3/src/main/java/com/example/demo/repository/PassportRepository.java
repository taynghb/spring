package com.example.demo.repository;

import com.example.demo.model.Client;
import com.example.demo.model.Passport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PassportRepository extends JpaRepository<Passport, Integer> {
    Optional<Passport> findBySeriaAndNumber(String seria, String number);
}
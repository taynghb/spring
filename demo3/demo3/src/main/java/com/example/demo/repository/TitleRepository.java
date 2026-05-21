package com.example.demo.repository;

import com.example.demo.model.Client;
import com.example.demo.model.Title;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TitleRepository extends JpaRepository<Title, Integer> {
    Optional<Title> findByService(String service);
}
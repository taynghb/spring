package com.example.demo.repository;

import com.example.demo.model.Account;
import com.example.demo.model.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Integer> {
    Page<Account> findByPosteId(Integer posteId, Pageable pageable);
    Page<Account> findByUsernameContainingIgnoreCase(String username, Pageable pageable);
    Page<Account> findByUsernameContainingIgnoreCaseAndPosteId(String username, Integer posteId, Pageable pageable);

}
package com.example.demo.service;

import com.example.demo.model.Account;
import com.example.demo.model.Poste;
import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.PosteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PosteRepository posteRepository;

    public Optional<Account> findById(Integer id) {
        return accountRepository.findById(id);
    }

    public Page<Account> findByPosteId(Integer posteId, Pageable pageable) {
        return accountRepository.findByPosteId(posteId, pageable);
    }

    public Page<Account> findByUsernameContainingIgnoreCase(String username, Pageable pageable) {
        return accountRepository.findByUsernameContainingIgnoreCase(username, pageable);
    }

    public Page<Account> findByUsernameContainingIgnoreCaseAndPosteId(String username, Integer posteId, Pageable pageable) {
        if (posteId != null) {
            return accountRepository.findByUsernameContainingIgnoreCaseAndPosteId(username, posteId, pageable);
        } else {
            return accountRepository.findByUsernameContainingIgnoreCase(username, pageable);
        }
    }
    public Page<Account> findAll(Pageable pageable) {
        return accountRepository.findAll(pageable);
    }

    public Account createAccount(Account account) {
        if (account.getPoste() != null && account.getPoste().getId() != null) {
            Poste poste = posteRepository.findById(account.getPoste().getId())
                    .orElseThrow(() -> new RuntimeException("Должность не найдена"));
            account.setPoste(poste);
        }
        return accountRepository.save(account);
    }

    public Account updateAccount(Integer id, Account account) {
        Account existing = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Аккаунт не найден с id: " + id));

        existing.setUsername(account.getUsername());
        existing.setPassword(account.getPassword());

        if (account.getPoste() != null && account.getPoste().getId() != null) {
            Poste poste = posteRepository.findById(account.getPoste().getId())
                    .orElseThrow(() -> new RuntimeException("Должность не найдена"));
            existing.setPoste(poste);
        }

        return accountRepository.save(existing);
    }

    public void deleteById(Integer id) {
        accountRepository.deleteById(id);
    }
}
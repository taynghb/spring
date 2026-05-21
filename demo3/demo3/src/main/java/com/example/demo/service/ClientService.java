package com.example.demo.service;

import com.example.demo.model.Client;

import com.example.demo.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ClientService {

    @Autowired
    private ClientRepository clientRepository;
//    @Autowired
//    private PassportService passportService;

    public Page<Client> findAll(Pageable pageable) {
        return clientRepository.findAll(pageable);
    }

    public Optional<Client> findById(Integer id) {
        return clientRepository.findById(id);
    }

    public Client save(Client client) {
        return clientRepository.save(client);
    }

    public void deleteById(Integer id) {
        clientRepository.deleteById(id);
    }

    public Page<Client> searchByFullName(String fullName, Pageable pageable) {
        return clientRepository.findByFullNameContainingIgnoreCase(fullName, pageable);
    }

    public Page<Client> searchByPhoneNumber(String phoneNumber, Pageable pageable) {
        return clientRepository.findByPhoneNumberContainingIgnoreCase(phoneNumber, pageable);
    }

    public Page<Client> searchByFullNameAndPhoneNumber(String fullName, String phoneNumber, Pageable pageable) {
        return clientRepository.findByFullNameContainingIgnoreCaseAndPhoneNumberContainingIgnoreCase(
                fullName, phoneNumber, pageable
        );
    }
//    public Client addPassportToClient(Integer clientId, Integer passportId) {
//        Client client = clientRepository.findById(clientId)
//                .orElseThrow(() -> new RuntimeException("Клиент не найден"));
//
//        Passport passport = passportService.getPassportById(passportId)
//                .orElseThrow(() -> new RuntimeException("Паспорт не найден"));
//
//        client.setPassport(passport);
//        passport.setClient(client);
//
//        passportService.savePassport(passport);
//        return clientRepository.save(client);
//    }

}
package com.example.demo.service;

import com.example.demo.model.Passport;
import com.example.demo.repository.PassportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class PassportService {

    @Autowired
    private PassportRepository passportRepository;

    public Page<Passport> getAllPassports(Pageable pageable) {
        return passportRepository.findAll(pageable);
    }

    public Optional<Passport> getPassportById(Integer id) {
        return passportRepository.findById(id);
    }

    public Optional<Passport> getPassportBySeriaAndNumber(String seria, String number) {
        return passportRepository.findBySeriaAndNumber(seria, number);
    }

    public Passport createPassport(Passport passport) {

        if (passport.getDate_passport() == null) {
            passport.setDate_passport(new Date());
        }
        return passportRepository.save(passport);
    }

    public Passport updatePassport(Integer id, Passport passport) {
        passport.setId(id);
        return passportRepository.save(passport);
    }

    public void deletePassport(Integer id) {
        passportRepository.deleteById(id);
    }

    public Passport savePassport(Passport passport) {
        return passportRepository.save(passport);
    }
}
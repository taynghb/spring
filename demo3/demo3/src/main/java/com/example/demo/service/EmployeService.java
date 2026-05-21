package com.example.demo.service;

import com.example.demo.model.Employe;
import com.example.demo.model.Poste;
import com.example.demo.repository.EmployeRepository;
import com.example.demo.repository.PosteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EmployeService {

    @Autowired
    private EmployeRepository employeRepository;

    @Autowired
    private PosteRepository posteRepository;

    public Page<Employe> findBySurnameContainingIgnoreCase(String surname, Pageable pageable) {
        return employeRepository.findBySurnameContainingIgnoreCase(surname, pageable);
    }

    public Page<Employe> findByNameContainingIgnoreCase(String name, Pageable pageable) {
        return employeRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    public Page<Employe> findEmployesByPosteId(Integer posteId, Pageable pageable) {
        return employeRepository.findByPostesId(posteId, pageable);
    }

    public Page<Employe> getAllEmployes(Pageable pageable) {
        return employeRepository.findAll(pageable);
    }

    public Optional<Employe> getEmployeById(Integer id) {
        return employeRepository.findById(id);
    }

    public Employe createEmploye(Employe employe) {
        return employeRepository.save(employe);
    }

    public Employe updateEmploye(Integer id, Employe employe) {
        Employe existing = employeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Сотрудник не найден с id: " + id));

        existing.setSurname(employe.getSurname());
        existing.setName(employe.getName());
        existing.setMiddleName(employe.getMiddleName());

        if (employe.getPostes() != null) {
            existing.getPostes().clear();
            for (Poste poste : employe.getPostes()) {
                if (poste.getId() != null) {
                    Poste managedPoste = posteRepository.findById(poste.getId())
                            .orElseThrow(() -> new RuntimeException("Должность не найдена: " + poste.getId()));
                    existing.getPostes().add(managedPoste);
                }
            }
        } else {
            existing.getPostes().clear();
        }

        return employeRepository.save(existing);
    }

    public List<Employe> findEmployesListByPosteId(Integer posteId) {
        return employeRepository.findListByPostesId(posteId);
    }

    public void deleteEmploye(Integer id) {
        employeRepository.deleteById(id);
    }
}
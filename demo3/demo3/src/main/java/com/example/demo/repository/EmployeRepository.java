package com.example.demo.repository;

import com.example.demo.model.Employe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeRepository extends JpaRepository<Employe, Integer> {

    Page<Employe> findBySurnameContainingIgnoreCase(String surname, Pageable pageable);

    Page<Employe> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Employe> findByPostesId(Integer posteId, Pageable pageable);

    List<Employe> findListByPostesId(Integer posteId);
}
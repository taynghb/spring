package com.example.demo.repository;

import com.example.demo.model.Poste;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PosteRepository extends JpaRepository<Poste, Integer> {
    Page<Poste> findByTitle(String title, Pageable pageable);
    @Query("SELECT DISTINCT p FROM Poste p LEFT JOIN FETCH p.employes WHERE p.id = :id")
    Optional<Poste> findByIdWithEmployes(@Param("id") Integer id);
}
package com.example.demo.service;

import com.example.demo.model.Poste;
import com.example.demo.repository.PosteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PosteService {
    @Autowired
    private PosteRepository posteRepository;
    public Page<Poste> findAll(Pageable pageable){
        return posteRepository.findAll(pageable);
    }
    public Optional<Poste> findById(Integer id) {
        return posteRepository.findById(id);
    }
    public void createPoste(Poste poste){
        posteRepository.save(poste);
    }
    public void deletePoste(Integer id){
        posteRepository.deleteById(id);
    }
    public Poste updatePoste(Integer id, Poste poste) {
        Poste existing = posteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Должность не найдена с id: " + id));

        existing.setTitle(poste.getTitle());
        existing.setSalary(poste.getSalary());
        return posteRepository.save(existing);
    }
    public List<Poste> findAllById(List<Integer> ids) {
        return posteRepository.findAllById(ids);
    }


    public Page<Poste> searchByTitle(String title, Pageable pageable) {
        return posteRepository.findByTitle(title, pageable);
    }
    @Transactional
    public Optional<Poste> findByIdWithEmployes(Integer id) {
        return posteRepository.findByIdWithEmployes(id);
    }
}

package com.example.demo.service;

import com.example.demo.model.Title;
import com.example.demo.repository.TitleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TitleService {

    @Autowired
    private TitleRepository titleRepository;

    public List<Title> getAllTitles() {
        return titleRepository.findAll();
    }

    public Page<Title> getAllTitles(Pageable pageable) {
        return titleRepository.findAll(pageable);
    }

    public Optional<Title> getTitleById(Integer id) {
        return titleRepository.findById(id);
    }

    public Optional<Title> getTitleByService(String service) {
        return titleRepository.findByService(service);
    }

    public Title createTitle(Title title) {
        return titleRepository.save(title);
    }

    public Title updateTitle(Integer id, Title title) {
        title.setId(id);
        return titleRepository.save(title);
    }

    public void deleteTitle(Integer id) {
        titleRepository.deleteById(id);
    }
}
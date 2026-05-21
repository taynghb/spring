package com.example.demo.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "title")
public class Title {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_title")
    private Integer id;

    @Column(name = "servise", nullable = false, length = 30)
    private String service;

    @OneToMany(mappedBy = "title", cascade = CascadeType.ALL)
    private List<Request> requests;

    public Title() {

    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getService() { return service; }
    public void setService(String service) { this.service = service; }

    public List<Request> getRequests() { return requests; }
    public void setRequests(List<Request> requests) { this.requests = requests; }
}

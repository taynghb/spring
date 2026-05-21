package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "employes")
public class Employe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_employee")
    private Integer id;

    @Column(name = "surname", nullable = false, length = 30)
    private String surname;

    @Column(name = "name_employee", nullable = false, length = 30)
    private String name;

    @Column(name = "middle_name", length = 30)
    private String middleName;

    @OneToMany(mappedBy = "employe", cascade = CascadeType.ALL)
    private List<Request> requests;

    @ManyToMany
    @JoinTable(
            name="employe_poste",
            joinColumns = @JoinColumn(name = "employee_ID"),
            inverseJoinColumns = @JoinColumn(name = "poste_ID")
    )
    private List<Poste> postes = new ArrayList<>();
    public List<Poste> getPostes() { return postes; }
    public void setPostes(List<Poste> postes) { this.postes = postes; }
    public Employe(String surname, String name, String middleName, List<Request> requests) {
        this.surname = surname;
        this.name = name;
        this.middleName = middleName;
        this.requests = requests;
    }

    public Employe() {}

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public List<Request> getRequests() {
        return requests;
    }

    public void setRequests(List<Request> requests) {
        this.requests = requests;
    }
}

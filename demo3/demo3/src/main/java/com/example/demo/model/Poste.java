package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "postes")
public class Poste {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_post")
    private Integer id;

    @NotBlank(message = "Название должности обязательно")
    @Size(max = 30, message = "Название не должно превышать 30 символов")
    @Column(name = "title_post", nullable = false, unique = true, length = 30)
    private String title;

    @NotNull(message = "Зарплата обязательна")
    @DecimalMin(value = "0.0", inclusive = false, message = "Зарплата должна быть больше 0")
    @DecimalMax(value = "99999999.99", message = "Зарплата не может превышать 99,999,999.99")
    @Column(name = "salary", nullable = false, precision = 10, scale = 2)
    private BigDecimal salary;

    @ManyToMany(mappedBy = "postes")
    private List<Employe> employes = new ArrayList<>();
    public Poste() {}

    public Poste(String title, BigDecimal salary) {
        this.title = title;
        this.salary = salary;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }

    public List<Employe> getEmployes() { return employes; }
    public void setEmployes(List<Employe> employes) { this.employes = employes; }
}


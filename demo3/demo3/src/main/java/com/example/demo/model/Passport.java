package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Table(name = "passports")
public class Passport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_passport")
    private Integer id;

    @NotBlank(message = "Серия обязательна")
    @Size(min = 4, max = 4, message = "Серия должна содержать ровно 4 цифры")
    @Column(name = "seria", nullable = false, length = 4)
    private String seria;

    @NotBlank(message = "Номер обязателен")
    @Size(min = 6, max = 6, message = "Номер должен содержать ровно 6 цифр")
    @Column(name = "number", nullable = false, length = 6)
    private String number;

    @NotNull(message = "Дата выдачи обязательна")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "date_passport", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date date_passport;

    @OneToOne(mappedBy = "passport")
    private Client client;

    public Passport() {}

    public Passport(String seria, String number, Date date_passport, Client client) {
        this.seria = seria;
        this.number = number;
        this.date_passport = date_passport;
        this.client = client;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getSeria() { return seria; }
    public void setSeria(String seria) { this.seria = seria; }

    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }

    public Date getDate_passport() { return date_passport; }
    public void setDate_passport(Date date_passport) { this.date_passport = date_passport; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
}
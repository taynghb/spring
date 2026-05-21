package com.example.demo.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_account")
    private  Integer Id;
    @NotBlank(message = "это поле обязательно")
    @Size(min = 1, max = 15)
    @Column(name = "username", nullable = false, length = 15, unique = true)
    private String username;

    @DecimalMin(value = "0", message = "Пароль не может быть отрицательным")
    @Column(name = "password", nullable = false, precision = 10, scale = 2)
    private BigDecimal password;

    @NotNull(message = "Должность обязательна")
    @ManyToOne
    @JoinColumn(name = "post_ID", nullable = false)
    private Poste poste;

    public Account(){}
    public Account(String username, BigDecimal password, Poste poste) {
        this.username = username;
        this.password = password;
        this.poste = poste;
    }

    public Integer getId() {return Id;}

    public void setId(Integer id) {Id = id;}

    public String getUsername() {return username;}

    public void setUsername(String username) {this.username = username;}

    public BigDecimal getPassword() {return password;}

    public void setPassword(BigDecimal password) {this.password = password;}

    public Poste getPoste() {return poste;}

    public void setPoste(Poste poste) {this.poste = poste;}
}

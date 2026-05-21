package com.example.demo.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name="contracts")

public class Contract {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_contract")
    private Integer id;
    @Size(min = 1, max = 100)
    @Column(name = "key_interest", nullable = false)
    private Integer keyInterest;

    @NotNull
    @Column(name = "term", nullable = false)
    private Integer term;

    @DecimalMin(value = "1", message = "сумма должна быть положительной")
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL)
    private List<Request> requests;

    public Contract() {}

    public Contract(Integer keyInterest, Integer term, BigDecimal amount) {
        this.keyInterest = keyInterest;
        this.term = term;
        this.amount = amount;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getKeyInterest() { return keyInterest; }
    public void setKeyInterest(Integer keyInterest) { this.keyInterest = keyInterest; }

    public Integer getTerm() { return term; }
    public void setTerm(Integer term) { this.term = term; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public List<Request> getRequests() { return requests; }
    public void setRequests(List<Request> requests) { this.requests = requests; }
}


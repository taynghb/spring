package com.example.demo.model;

import jakarta.persistence.*;
import org.hibernate.annotations.FilterJoinTable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

@Entity
@Table(name = "requests")
public class Request {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_requests")
    private Integer id;

    @Column(name = "date_of_request", nullable = false)
    private LocalDate requestDate;

    @Column(name = "debt", nullable = false, precision = 10, scale = 2)
    private BigDecimal debt;

    @ManyToOne
    @JoinColumn(name = "title_ID", nullable = false)
    private Title title;
    @ManyToOne
    @JoinColumn(name = "contract_ID", nullable = false)
    private Contract contract;
    @ManyToOne
    @JoinColumn(name = "employee_ID", nullable = false)
    private Employe employe;
    @ManyToOne
    @JoinColumn(name = "client_ID", nullable = false)
    private Client client;


    public Request() {}

    public Request(Title title, Contract contract, LocalDate requestDate,
                   Employe employe, Client client, BigDecimal debt) {
        this.title = title;
        this.contract = contract;
        this.requestDate = requestDate;
        this.employe = employe;
        this.client = client;
        this.debt = debt;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Title getTitle() { return title; }
    public void setTitle(Title title) { this.title = title; }

    public Contract getContract() { return contract; }
    public void setContract(Contract contract) { this.contract = contract; }

    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }

    public Employe getEmploye() { return employe; }
    public void setEmploye(Employe employe) { this.employe = employe; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public BigDecimal getDebt() { return debt; }
    public void setDebt(BigDecimal debt) { this.debt = debt; }
}

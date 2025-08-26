package com.test.demo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "transaction")
@Data
public class Transaction {
    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    @Column(name="transaction_id")
    private Integer id;

    private String status;
    private Double amount;
    private LocalDate date;
    private LocalTime time;
    @ManyToOne // fetch type eager by default
    @JoinColumn(name = "wallet_id")
    private Wallet wallet;
}

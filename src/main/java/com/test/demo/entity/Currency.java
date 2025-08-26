package com.test.demo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Table(name = "currency")
@Data
public class Currency {
    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    @Column(name="currency_id")
    private Integer id;

    private String name;
    private String abbrevation;

    @OneToMany(mappedBy = "currency" )
    private List<Wallet> wallets;

}

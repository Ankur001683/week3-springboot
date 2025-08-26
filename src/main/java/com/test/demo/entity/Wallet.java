package com.test.demo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table( name ="wallet")
@Data
public class Wallet {
    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    @Column(name="wallet_id")
    private Integer id;

    private Double balance =0.0;

    @ManyToOne
    @JoinColumn(name = "currency_id")
    private Currency currency;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "wallet" , cascade = CascadeType.ALL,fetch=FetchType.EAGER)
    private List<Transaction> transactions = new ArrayList<>();


}

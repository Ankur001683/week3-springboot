package com.test.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    @Column(name="user_id")
    private Integer id;

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @Email
    @Column(unique = true)
    private String emailId;

    @OneToOne(mappedBy = "user" , cascade = CascadeType.ALL)
    private Wallet wallet;


}

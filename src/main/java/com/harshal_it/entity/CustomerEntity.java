package com.harshal_it.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;

@Entity
@Setter
@Getter
@Table(name = "customer")
public class CustomerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long customerId;
    private String email;
    private String password;
    private String passwordUpdated;
    private String phoneNo;
    @CreationTimestamp
    private LocalDate createdOn;
    @CreationTimestamp
    private LocalDate modifiedOn;
}

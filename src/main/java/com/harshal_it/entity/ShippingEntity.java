package com.harshal_it.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
@Table(name = "shipping_address")
public class ShippingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String houseNo;
    private String street;
    private String city;
    private String state;
    private String zipCode;
    private String addressType;
    private String deleteSw;


    @ManyToOne
    @JoinColumn(name = "customer_id")
    private CustomerEntity customer;

}

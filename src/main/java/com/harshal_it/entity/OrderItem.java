package com.harshal_it.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
@Table(name = "order_item")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemId;
    private String imageUrl;
    private Integer quantity;
    private Double unitPrice;
    @ManyToOne
    @JoinColumn(name = "order_id")
    private OrderEntity order;
    private String productName;
}

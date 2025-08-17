package com.njust.foodswift.entity;


import lombok.Data;

@Data
public class Cart {
    private Integer id;
    private Integer customerId;
    private Integer productId;
    private Integer quantity = 1;
    private Product product;
}

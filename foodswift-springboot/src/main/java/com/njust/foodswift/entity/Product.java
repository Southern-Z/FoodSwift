package com.njust.foodswift.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class Product {
    private Integer id;
    private Integer businessId; // 商家ID
    private String name;
    private Double price=0.0;
    private Integer stock=0;
    private String type;
    private String description;
    private String url;
}
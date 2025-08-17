package com.njust.foodswift.entity;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;



@Data
public class OrderProduct {
    private Integer id;
    private Integer orderId;
    private Integer productId; // 允许为null
    private Integer quantity = 1;
    private Double unitPrice;
    private String productUrl;
    private String productName;
    private String productType;
}

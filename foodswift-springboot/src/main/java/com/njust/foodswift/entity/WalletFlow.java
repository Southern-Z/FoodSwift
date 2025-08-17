package com.njust.foodswift.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WalletFlow {
    private Integer id;
    private Integer userId;
    private String userType; // customer/business/deliverman
    private Double amount;
    private String type; // recharge/payment/refund/income/withdraw
    private String tradeNo;
    private LocalDateTime tradeTime;
    private Integer relatedOrder; // 关联订单ID
}

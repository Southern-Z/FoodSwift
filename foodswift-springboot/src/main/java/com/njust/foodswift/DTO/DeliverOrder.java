package com.njust.foodswift.DTO;

import com.njust.foodswift.entity.OrderProduct;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class DeliverOrder {
    private Integer id;
    private Integer customerId; // 顾客ID
    private Integer businessId; // 商家ID
    private Integer delivermanId; // 配送员ID
    private LocalDateTime createTime;
    private LocalDateTime finishTime;
    private Double totalAmount;
    private Integer status; // 0=制作中,1=召集骑手,2=配送中,3=已完成
    private String deliveryAddress;
    private String contactPhone;
    private String remark;
    private List<OrderProduct> orderProduct;
    private String customerName;
    private String businessName;
    private String businessAddress;

}

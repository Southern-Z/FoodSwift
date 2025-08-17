package com.njust.foodswift.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.sql.Date;

@Data
public class User {
    private Integer id;
    private String userName;
    private String password;
    private String userType; // 枚举字符串: admin/business/customer/deliverman
    private String name;
    private String gender; // 男/女/其他
    private String telephone;
    private String url;
    private Double balance=0.0;
    private Integer status = 1;
    private String address;
    private String idCard;
    private String shopName;
    private Date birthday;
    private String vType;
    private String vBrand;
}

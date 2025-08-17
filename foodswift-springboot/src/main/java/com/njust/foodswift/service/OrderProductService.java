package com.njust.foodswift.service;


import com.njust.foodswift.mapper.OrderProductDao;
import com.njust.foodswift.entity.OrderProduct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class OrderProductService {

    @Autowired
    private OrderProductDao orderProductDao;
    public void insertOrderProduct(OrderProduct orderProduct) {
        orderProductDao.insertOrderProduct(orderProduct);
    }

    public List<OrderProduct> selectOrderByOrderId(int orderId) {
        return orderProductDao.selectOrderByOrderId(orderId);
    }
}

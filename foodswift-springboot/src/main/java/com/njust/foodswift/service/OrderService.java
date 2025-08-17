package com.njust.foodswift.service;

import com.njust.foodswift.entity.Order;
import com.njust.foodswift.entity.OrderProduct;
import com.njust.foodswift.mapper.OrderDao;
import com.njust.foodswift.mapper.OrderProductDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    @Autowired
    private OrderDao orderDao;

    public void insertOrder(Order order){
        orderDao.insertOrder(order);
    }

    public List<Order> getOrdersByCustomerId(Integer customerId){
        return orderDao.getOrdersByCustomerId(customerId);
    }

    public Order getOrderById(Integer orderId){
        return orderDao.getOrderById(orderId);
    }

    public void updateOrderStatus(Integer orderId,Integer status){
        orderDao.updateOrderStatus(orderId,status);
    }
    public List<Order> selectOrderByBusinessId(Integer businessId){
        return orderDao.selectOrderByBusinessId(businessId);
    }
    public List<Order> getOrdersByDeliverId(Integer deliverId){
        return orderDao.getOrdersByDeliverId(deliverId);
    }
    public List<Order> getOrdersByStatus(Integer status){
        return orderDao.getOrdersByStatus(status);
    }
    public void updateDelivermanId(Integer orderId,Integer deliverId){
        orderDao.updateDelivermanId(orderId,deliverId);
    }
}

package com.njust.foodswift.mapper;

import com.njust.foodswift.entity.Order;

import java.util.List;

public interface OrderDao {
    void insertOrder(Order order);
    List<Order> selectOrderByBusinessId(int businessId);
    List<Order> getOrdersByCustomerId(Integer customerId);
    List<Order> getOrdersByDeliverId(Integer deliverId);
    List<Order> getOrdersByStatus(Integer status);
    Order getOrderById(Integer orderId);
    void updateOrderStatus(Integer orderId,int status);
    void updateDelivermanId(Integer orderId,Integer deliverId);
}

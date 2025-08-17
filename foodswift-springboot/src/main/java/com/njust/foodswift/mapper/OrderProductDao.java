package com.njust.foodswift.mapper;

import com.njust.foodswift.entity.OrderProduct;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OrderProductDao {
    void insertOrderProduct(OrderProduct orderProduct);
    List<OrderProduct> selectOrderByOrderId(int orderId);
}

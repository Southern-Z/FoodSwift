package com.njust.foodswift.mapper;

import com.njust.foodswift.entity.Cart;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CartDao {
    void addCart(Cart cart);
    void deleteCartById(int customerId);
    List<Cart> selectCartById(int customerId);
    void deleteCartByProductId(int productId);
    void updateCart(Cart cart);
}

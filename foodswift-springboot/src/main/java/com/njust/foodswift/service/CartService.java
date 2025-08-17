package com.njust.foodswift.service;

import com.njust.foodswift.mapper.CartDao;
import com.njust.foodswift.entity.Cart;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class CartService {

    @Autowired
    private CartDao cartDao;
    public void addCart(Cart cart) {
        cartDao.addCart(cart);
    }

    public void deleteCartById(int customerId) {
        cartDao.deleteCartById(customerId);
    }

    public void deleteCartByProductId(int productId) {
        cartDao.deleteCartByProductId(productId);
    }

    public List<Cart> getCartByCustomerId(int customerId) {
        return cartDao.selectCartById(customerId);
    }

    public void updateCart(Cart cart) {
        cartDao.updateCart(cart);
    }
}

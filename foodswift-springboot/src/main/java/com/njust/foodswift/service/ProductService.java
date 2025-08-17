package com.njust.foodswift.service;

import com.njust.foodswift.mapper.ProductDao;
import com.njust.foodswift.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class ProductService {

    @Autowired
    private ProductDao productDao;
    public List<Product> SelectAllProduct() {
        return productDao.SelectAllProduct();
    }

    public List<Product> SelectByBusinessId(Integer businessId) {
        return productDao.selectByBusinessId(businessId);
    }

    public void updateProduct(Product product) {
        productDao.updateProduct(product);
    }

    public Product selectById(int Id){
        return productDao.selectById(Id);
    }

    public void deleteProduct(int id) {
        productDao.deleteProduct(id);
    }
    public void insertProduct(Product product) {
        productDao.insertProduct(product);
    }
}

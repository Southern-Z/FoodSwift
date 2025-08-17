package com.njust.foodswift.mapper;

import com.njust.foodswift.entity.Product;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ProductDao {
    List<Product> SelectAllProduct();
    void updateProduct(Product product);
    Product selectById(int Id);
    List<Product> selectByBusinessId(Integer businessId);
    void deleteProduct(int Id);
    void insertProduct(Product product);
}

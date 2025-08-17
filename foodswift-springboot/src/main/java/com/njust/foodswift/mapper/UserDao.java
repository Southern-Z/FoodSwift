package com.njust.foodswift.mapper;

import com.njust.foodswift.entity.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserDao {
    User findByUsername(String username,String password);
    void updateAvatar(Integer customerId,String avatarUrl);
    void updateUser(User user);
    void updateBalance(Integer customerId,Double balance);
    User findById(Integer Id);
    void insertUser(User user);
    void updateStatus(Integer Id,Integer status);
    List<User> selectAll();
}

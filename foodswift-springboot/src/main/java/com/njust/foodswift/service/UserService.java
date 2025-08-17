package com.njust.foodswift.service;

import com.njust.foodswift.mapper.UserDao;
import com.njust.foodswift.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.naming.AuthenticationException;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserDao userMapper;

    public User authenticate(String username, String password, String userType) throws AuthenticationException {
        // 1. 根据用户名查询用户
        User user = userMapper.findByUsername(username,password);

        // 2. 验证用户是否存在
        if (user == null) {
            throw new AuthenticationException("用户名或密码错误");
        }

        // 3. 验证用户类型
        if (!userType.equals(user.getUserType())) {
            throw new AuthenticationException("用户类型不匹配");
        }

        // 5. 验证用户状态
        if (user.getStatus()==0) {
            throw new AuthenticationException("用户已被禁用");
        }

        return user;
    }

    public void updateAvatar(Integer customerId, String avatarUrl) throws AuthenticationException {
        userMapper.updateAvatar(customerId,avatarUrl);
    }

    public void updateUser(User user) throws AuthenticationException {
        userMapper.updateUser(user);
    }

    public void updateBalance(Integer customerId, Double balance) throws AuthenticationException {
        userMapper.updateBalance(customerId,balance);
    }

    public User findById(Integer Id) {
        return userMapper.findById(Id);
    }

    public void insertUser(User user) throws AuthenticationException {
        userMapper.insertUser(user);
    }

    public List<User> selectAll() {
        return userMapper.selectAll();
    }
    public void updateStatus(Integer Id,Integer status) {
        userMapper.updateStatus(Id,status);
    }
}

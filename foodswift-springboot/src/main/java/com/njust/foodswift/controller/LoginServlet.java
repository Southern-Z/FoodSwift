package com.njust.foodswift.controller;

import com.njust.foodswift.entity.User;
import com.njust.foodswift.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.naming.AuthenticationException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/log")
public class LoginServlet {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody Map<String, String> credentials) throws AuthenticationException {
        try {
            String username = credentials.get("username");
            String password = credentials.get("password");
            String userType = credentials.get("userType");

            // 验证用户
            User user = userService.authenticate(username, password, userType);

            // 创建响应
            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("code", 200);
            responseBody.put("message", "success");
            responseBody.put("data", Map.of(
                    "token", generateSimpleToken(user),
                    "userInfo", user
            ));
            return ResponseEntity.ok(responseBody);
        } catch (AuthenticationException e) {
            // 认证异常返回401
            Map<String, Object> errorBody = new HashMap<>();
            errorBody.put("code", 401);
            errorBody.put("message", e.getMessage());
            return ResponseEntity.status(401).body(errorBody);
        } catch (Exception e) {
            // 其他异常返回500并记录日志
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "服务器内部错误"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody User registerUser) throws AuthenticationException {

            userService.insertUser(registerUser);
            // 创建响应
            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("code", 200);
            responseBody.put("message", "success");
            return ResponseEntity.ok(responseBody);

    }

    // 生成简单token（实际项目应使用JWT）
    private String generateSimpleToken(User user) {
        return "token_" + user.getId() + "_" + System.currentTimeMillis();
    }
}

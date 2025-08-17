package com.njust.foodswift.controller;

import com.njust.foodswift.Utils.TokenUtils;
import com.njust.foodswift.entity.User;
import com.njust.foodswift.entity.WalletFlow;
import com.njust.foodswift.service.FileStorageService;
import com.njust.foodswift.service.UserService;
import com.njust.foodswift.service.WalletFlowService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.naming.AuthenticationException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/customer")
public class CustomerServlet {
    @Autowired
    private UserService userService;
    @Autowired
    private WalletFlowService walletFlowService;
    @Autowired
    private FileStorageService fileStorageService;
    @Autowired
    private TokenUtils tokenUtils;


    @PostMapping("/selectAll")
    public ResponseEntity<Map<String, Object>> selectAll( HttpServletRequest request){

        List<User> user = userService.selectAll();
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", user);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/info")
    public ResponseEntity<Map<String, Object>> info( HttpServletRequest request){

        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }

        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        User user = userService.findById(id);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", user);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/wallet")
    public ResponseEntity<Map<String, Object>> wallet( HttpServletRequest request){

        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }

        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        User user = userService.findById(id);
        List<WalletFlow> list=walletFlowService.getById(id, user.getUserType());
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("transactions", list);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {

        try {
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("token_")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                        Map.of("code", 401, "message", "未提供有效的 Token")
                );
            }

            // 解析 Token 获取用户 ID
            Integer customerId = tokenUtils.getUserIdFromToken(token);
            String avatarUrl = fileStorageService.updateAvatar(file);
            String fullAvatarUrl = "http://localhost:8080" + avatarUrl;
            userService.updateAvatar(customerId,fullAvatarUrl);
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "头像上传成功");
            response.put("avatarUrl", fullAvatarUrl);

            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "头像上传失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (AuthenticationException e) {
            throw new RuntimeException(e);
        }
    }

    @PostMapping("/update")
    public ResponseEntity<Map<String, Object>> updateProfile(@RequestBody User updatedUser,HttpServletRequest request) throws AuthenticationException {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }

        // 解析 Token 获取用户 ID
        Integer customerId = tokenUtils.getUserIdFromToken(token);
        updatedUser.setId(customerId);
        System.out.println(updatedUser.toString());
        userService.updateUser(updatedUser);
        return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "更新成功",
                "data", updatedUser
        ));
    }
    @PostMapping("/updatepw")
    public ResponseEntity<Map<String, Object>> updatepw(@RequestBody Map<String, String> credentials,HttpServletRequest request) throws AuthenticationException {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }

        // 解析 Token 获取用户 ID
        Integer customerId = tokenUtils.getUserIdFromToken(token);
        User user = userService.findById(customerId);
        user.setPassword(credentials.get("password"));
        System.out.println(user.getPassword());
        userService.updateUser(user);
        return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "更新成功",
                "data", user
        ));
    }
    @PostMapping("/transaction")
    public ResponseEntity<Map<String, Object>> transaction(@RequestBody Map<String, String> credentials, HttpServletRequest request) throws AuthenticationException {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }
        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);

        User user=userService.findById(id);
        double amount = Double.parseDouble(credentials.get("amount"));
        String type=credentials.get("type");
        StringBuilder sb=new StringBuilder();
        if("recharge".equals(type)){
            sb.append("RE");
        }else {
            amount=-amount;
            if("withdraw".equals(type)){
                sb.append("WD");
            }else {
                sb.append("PY");
            }
        }
        userService.updateBalance(id,user.getBalance()+amount);
        WalletFlow walletFlow=new WalletFlow();
        walletFlow.setUserId(id);
        walletFlow.setAmount(amount);
        walletFlow.setType(type);
        walletFlow.setUserType(user.getUserType());
        walletFlow.setTradeTime(LocalDateTime.now());
        walletFlow.setTradeNo(sb.toString()+System.currentTimeMillis());
        walletFlowService.insertWalletFlow(walletFlow);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "交易成功");
        response.put("data", Map.of("balance",user.getBalance(),"transaction",walletFlow));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/updateStatus")
    public ResponseEntity<Map<String, Object>> updateStatus(@RequestBody Map<String, String> credentials, HttpServletRequest request) throws AuthenticationException {
        int id=Integer.parseInt(credentials.get("id"));
        int status=Integer.parseInt(credentials.get("status"));
        userService.updateStatus(id,status);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        return ResponseEntity.ok(response);
    }

}

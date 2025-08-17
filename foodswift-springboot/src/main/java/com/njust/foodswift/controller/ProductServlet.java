package com.njust.foodswift.controller;


import com.njust.foodswift.Utils.TokenUtils;
import com.njust.foodswift.entity.Product;
import com.njust.foodswift.service.FileStorageService;
import com.njust.foodswift.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.naming.AuthenticationException;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/product")
public class ProductServlet {
    @Autowired
    private ProductService productService;
    @Autowired
    private TokenUtils tokenUtils;
    @Autowired
    private FileStorageService fileStorageService;


    @PostMapping("/get")
    public ResponseEntity<Map<String, Object>> getAll(HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }

        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        List<Product>products=productService.SelectAllProduct();
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", products);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/select")
    public ResponseEntity<Map<String, Object>> select(HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }

        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        List<Product>products=productService.SelectByBusinessId(id);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", products);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/delete")
    public ResponseEntity<Map<String, Object>> delete(@RequestBody Map<String, String> credentials,HttpServletRequest request){
        productService.deleteProduct(Integer.parseInt(credentials.get("productId")));
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/update")
    public ResponseEntity<Map<String, Object>> update(@RequestBody Product product,HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }
        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        product.setBusinessId(id);
        productService.updateProduct(product);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> add(@RequestBody Product product,HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }
        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        product.setBusinessId(id);
        productService.insertProduct(product);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", product.getId());
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> upload(
            @RequestParam("file") MultipartFile file) {

        try {
            String avatarUrl = fileStorageService.updateAvatar(file);
            String fullAvatarUrl = "http://localhost:8080" + avatarUrl;
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "图片上传成功");
            response.put("data", fullAvatarUrl);

            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "上传失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}

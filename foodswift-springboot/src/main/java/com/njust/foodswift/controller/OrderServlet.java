package com.njust.foodswift.controller;


import com.njust.foodswift.DTO.DeliverOrder;
import com.njust.foodswift.Utils.TokenUtils;
import com.njust.foodswift.entity.Comment;
import com.njust.foodswift.entity.Order;
import com.njust.foodswift.entity.User;
import com.njust.foodswift.entity.WalletFlow;
import com.njust.foodswift.service.OrderProductService;
import com.njust.foodswift.service.OrderService;
import com.njust.foodswift.service.UserService;
import com.njust.foodswift.service.WalletFlowService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.naming.AuthenticationException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/order")
public class OrderServlet {

    private final TokenUtils tokenUtils;
    private final OrderService orderService;
    private final OrderProductService orderProductService;
    private final UserService userService;
    private final WalletFlowService walletFlowService;

    public OrderServlet(TokenUtils tokenUtils, OrderService orderService, OrderProductService orderProductService, UserService userService, WalletFlowService walletFlowService) {
        this.tokenUtils = tokenUtils;
        this.orderService = orderService;
        this.orderProductService = orderProductService;
        this.userService = userService;
        this.walletFlowService = walletFlowService;
    }

    @PostMapping("/orders")
    public ResponseEntity<Map<String, Object>> orders(HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }
        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        List<Order>orders=orderService.getOrdersByCustomerId(id);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", orders);
        return ResponseEntity.ok(responseBody);
    }
    @PostMapping("/getOrder")
    public ResponseEntity<Map<String, Object>> getOrder(@RequestBody Map<String, String> credentials,HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }
        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        Integer orderId= Integer.valueOf(credentials.get("orderId"));
        Order order=orderService.getOrderById(orderId);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", order);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/complete")
    public ResponseEntity<Map<String, Object>> complete(@RequestBody Map<String, String> credentials,HttpServletRequest request) throws AuthenticationException {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }
        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        Integer orderId= Integer.valueOf(credentials.get("orderId"));
        User user=userService.findById(id);
        Order order=orderService.getOrderById(orderId);
        userService.updateBalance(id,user.getBalance()+order.getTotalAmount());
        orderService.updateOrderStatus(orderId,1);
        WalletFlow walletFlow=new WalletFlow();
        walletFlow.setRelatedOrder(orderId);
        walletFlow.setType("income");
        walletFlow.setAmount(order.getTotalAmount());
        walletFlow.setUserType(user.getUserType());
        walletFlow.setUserId(id);
        walletFlow.setTradeTime(LocalDateTime.now());
        walletFlow.setTradeNo("IN"+System.currentTimeMillis());
        walletFlowService.insertWalletFlow(walletFlow);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/selectByBusiness")
    public ResponseEntity<Map<String, Object>> selectByBusiness(HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }
        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        List<Order>order=orderService.selectOrderByBusinessId(id);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", order);
        return ResponseEntity.ok(responseBody);
    }
    @PostMapping("/deliverer-orders")
    public ResponseEntity<Map<String, Object>> deliverer(HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }
        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        List<Order>orders=orderService.getOrdersByDeliverId(id);
        List<DeliverOrder>deliverOrders=new ArrayList<>();
        for(Order order:orders){
            DeliverOrder deliverOrder=new DeliverOrder();
            deliverOrder.setId(order.getId());
            deliverOrder.setCustomerId(order.getCustomerId());
            deliverOrder.setBusinessId(order.getBusinessId());
            deliverOrder.setCustomerId(order.getCustomerId());
            deliverOrder.setOrderProduct(order.getOrderProduct());
            deliverOrder.setRemark(order.getRemark());
            deliverOrder.setStatus(order.getStatus());
            deliverOrder.setContactPhone(order.getContactPhone());
            deliverOrder.setCreateTime(order.getCreateTime());
            deliverOrder.setTotalAmount(order.getTotalAmount());
            deliverOrder.setFinishTime(order.getFinishTime());
            deliverOrder.setDeliveryAddress(order.getDeliveryAddress());
            deliverOrder.setCustomerName(userService.findById(order.getCustomerId()).getName());
            deliverOrder.setBusinessName(userService.findById(order.getBusinessId()).getName());
            deliverOrder.setBusinessAddress(userService.findById(order.getBusinessId()).getAddress());
            deliverOrders.add(deliverOrder);

        }
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", deliverOrders);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/{orderId}/start-delivery")
    public ResponseEntity<Map<String, Object>> start(@PathVariable("orderId") Integer orderId){

        orderService.updateOrderStatus(orderId,2);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        return ResponseEntity.ok(responseBody);
    }
    @PostMapping("/{orderId}/complete-delivery")
    public ResponseEntity<Map<String, Object>> complete(HttpServletRequest request,@PathVariable("orderId") Integer orderId) throws AuthenticationException {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }
        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        orderService.updateOrderStatus(orderId,3);
        User user=userService.findById(id);
        userService.updateBalance(id,user.getBalance()+5.0);
        WalletFlow walletFlow=new WalletFlow();
        walletFlow.setRelatedOrder(orderId);
        walletFlow.setType("income");
        walletFlow.setAmount(5.00);
        walletFlow.setUserType(user.getUserType());
        walletFlow.setUserId(id);
        walletFlow.setTradeTime(LocalDateTime.now());
        walletFlow.setTradeNo("IN"+System.currentTimeMillis());
        walletFlowService.insertWalletFlow(walletFlow);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        return ResponseEntity.ok(responseBody);
    }
    @PostMapping("/pending-orders")
    public ResponseEntity<Map<String, Object>> pending(HttpServletRequest request){

        List<Order>orders=orderService.getOrdersByStatus(1);
        List<DeliverOrder>deliverOrders=new ArrayList<>();
        for(Order order:orders){
            if(order.getDelivermanId()!=null){continue;}
            DeliverOrder deliverOrder=new DeliverOrder();
            deliverOrder.setId(order.getId());
            deliverOrder.setCustomerId(order.getCustomerId());
            deliverOrder.setBusinessId(order.getBusinessId());
            deliverOrder.setCustomerId(order.getCustomerId());
            deliverOrder.setOrderProduct(order.getOrderProduct());
            deliverOrder.setRemark(order.getRemark());
            deliverOrder.setStatus(order.getStatus());
            deliverOrder.setContactPhone(order.getContactPhone());
            deliverOrder.setCreateTime(order.getCreateTime());
            deliverOrder.setTotalAmount(order.getTotalAmount());
            deliverOrder.setFinishTime(order.getFinishTime());
            deliverOrder.setDeliveryAddress(order.getDeliveryAddress());
            deliverOrder.setCustomerName(userService.findById(order.getCustomerId()).getName());
            deliverOrder.setBusinessName(userService.findById(order.getBusinessId()).getName());
            deliverOrder.setBusinessAddress(userService.findById(order.getBusinessId()).getAddress());
            deliverOrders.add(deliverOrder);
        }
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", deliverOrders);
        return ResponseEntity.ok(responseBody);
    }
    @PostMapping("/{orderId}/accept")
    public ResponseEntity<Map<String, Object>> accept(@PathVariable("orderId") Integer orderId,HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }
        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        orderService.updateDelivermanId(orderId,id);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        return ResponseEntity.ok(responseBody);
    }
}

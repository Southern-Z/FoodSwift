package com.njust.foodswift.controller;

import com.njust.foodswift.Utils.TokenUtils;
import com.njust.foodswift.entity.*;
import com.njust.foodswift.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.naming.AuthenticationException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/cart")
public class CartServlet {

    @Autowired
    private CartService cartService;
    @Autowired
    private TokenUtils tokenUtils;
    @Autowired
    private ProductService productService;
    @Autowired
    private UserService userService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private OrderProductService orderProductService;
    @Autowired
    private WalletFlowService walletFlowService;

    @PostMapping("/count")
    public ResponseEntity<Map<String, Object>> wallet(HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }

        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        int count=cartService.getCartByCustomerId(id).size();
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("count", count);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> add(@RequestBody Map<String, String> credentials,HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }

        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        Integer productId= Integer.valueOf(credentials.get("productId"));
        Integer quantity = Integer.valueOf(credentials.get("quantity"));
        Cart cart=new Cart();
        cart.setProductId(productId);
        cart.setQuantity(quantity);
        cart.setCustomerId(id);
        cartService.addCart(cart);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("success", true);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/clear")
    public ResponseEntity<Map<String, Object>> clear(HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }

        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        cartService.deleteCartById(id);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("success", true);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/getMoney")
    public ResponseEntity<Map<String, Object>> getMoney(HttpServletRequest request){
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }

        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        List<Cart>carts=cartService.getCartByCustomerId(id);
        int count=carts.size();
        double total=0.0;
        for(Cart cart:carts){
            total+=cart.getProduct().getPrice()* cart.getQuantity();
        }
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("count", count);
        responseBody.put("total", total);
        return ResponseEntity.ok(responseBody);
    }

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
        List<Cart>carts=cartService.getCartByCustomerId(id);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("carts", carts);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/delete")
    public ResponseEntity<Map<String, Object>> delete(@RequestBody Map<String, String> credentials,HttpServletRequest request){

        cartService.deleteCartByProductId(Integer.valueOf(credentials.get("productId")));
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, Object>> checkout(@RequestBody Map<String, String> credentials, HttpServletRequest request) throws AuthenticationException {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }

        // 解析 Token 获取用户 ID
        Integer customerId = tokenUtils.getUserIdFromToken(token);
        User user = userService.findById(customerId);
        String remark = credentials.get("remark");
        List<Cart> carts = cartService.getCartByCustomerId(customerId);

        // 按商家ID分组购物车商品
        Map<Integer, List<Cart>> businessCartsMap = carts.stream()
                .filter(cart -> cart.getProduct() != null) // 过滤无效商品
                .collect(Collectors.groupingBy(cart -> cart.getProduct().getBusinessId()));

        // 总支付金额（所有订单的总和）
        double totalPayment = 0.0;
        List<Integer> orderIds = new ArrayList<>();

        // 为每个商家创建独立订单
        for (Map.Entry<Integer, List<Cart>> entry : businessCartsMap.entrySet()) {
            Integer businessId = entry.getKey();
            List<Cart> businessCarts = entry.getValue();

            // 计算单个商家订单的总金额（含配送费）
            double businessTotal = 5.0; // 默认配送费5元
            for (Cart cart : businessCarts) {
                businessTotal += cart.getProduct().getPrice() * cart.getQuantity();
                Product product=cart.getProduct();
                product.setStock(product.getStock()-cart.getQuantity());
                productService.updateProduct(product);
            }
            totalPayment += businessTotal;

            // 创建订单
            Order order = new Order();
            order.setCustomerId(customerId);
            order.setBusinessId(businessId); // 新增：关联商家ID
            order.setCreateTime(LocalDateTime.now());
            order.setTotalAmount(businessTotal);
            order.setRemark(remark);
            order.setStatus(0);
            order.setContactPhone(user.getTelephone());
            order.setDeliveryAddress(user.getAddress());
            orderService.insertOrder(order);
            orderIds.add(order.getId());

            // 创建订单商品明细
            for (Cart cart : businessCarts) {
                Product product = cart.getProduct();
                OrderProduct orderProduct = new OrderProduct();
                orderProduct.setProductId(product.getId());
                orderProduct.setQuantity(cart.getQuantity());
                orderProduct.setOrderId(order.getId());
                orderProduct.setProductName(product.getName());
                orderProduct.setProductType(product.getType());
                orderProduct.setUnitPrice(product.getPrice());
                orderProduct.setProductUrl(product.getUrl());
                orderProductService.insertOrderProduct(orderProduct);
            }
        }

        // 统一支付处理
        userService.updateBalance(customerId, user.getBalance() - totalPayment);

        // 记录钱包流水
        WalletFlow walletFlow = new WalletFlow();
        walletFlow.setUserId(customerId);
        walletFlow.setUserType("customer");
        walletFlow.setAmount(-totalPayment);
        walletFlow.setType("payment");
        walletFlow.setTradeNo("PY" + System.currentTimeMillis());
        walletFlow.setTradeTime(LocalDateTime.now());
        walletFlow.setRelatedOrder(orderIds.get(0)); // 关联主订单ID
        walletFlowService.insertWalletFlow(walletFlow);

        // 清空购物车
        cartService.deleteCartById(customerId);

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("success", true);
        responseBody.put("orderIds", orderIds); // 返回所有订单ID
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/update")
    public ResponseEntity<Map<String, Object>> update(@RequestBody Map<String, String> credentials,HttpServletRequest request){

        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }

        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        Cart cart=new Cart();
        Integer productId=Integer.parseInt(credentials.get("productId"));
        Integer quantity=Integer.parseInt(credentials.get("quantity"));
        cart.setProductId(productId);
        cart.setQuantity(quantity);
        cart.setCustomerId(id);
        cartService.updateCart(cart);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        return ResponseEntity.ok(responseBody);
    }
}

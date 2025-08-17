package com.njust.foodswift.controller;

import com.njust.foodswift.entity.User;
import com.njust.foodswift.entity.WalletFlow;
import com.njust.foodswift.service.UserService;
import com.njust.foodswift.service.WalletFlowService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/walletFlow")
public class WalletServlet {

    @Autowired
    private  UserService userService;
    @Autowired
    private WalletFlowService walletFlowService;


    @PostMapping("/list")
    public ResponseEntity<Map<String, Object>> selectAll(HttpServletRequest request){

        List<WalletFlow> walletFlows = walletFlowService.selectAll();
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", walletFlows);
        return ResponseEntity.ok(responseBody);
    }
}

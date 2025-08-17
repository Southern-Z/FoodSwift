package com.njust.foodswift.Utils;

import org.springframework.stereotype.Component;


//通过token获取id
@Component
public class TokenUtils {

    /**
     * 从 Token 中提取用户 ID
     * @param token 格式为 "token_用户ID_时间戳"
     * @return 用户 ID
     */
    public Integer getUserIdFromToken(String token) {
        if (token == null || !token.startsWith("token_")) {
            throw new IllegalArgumentException("无效的 Token");
        }

        try {
            // 分割 Token：token_123_1699776000000
            String[] parts = token.split("_");
            if (parts.length >= 2) {
                return Integer.valueOf(parts[1]); // 提取用户 ID 部分
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Token 格式错误", e);
        }

        throw new IllegalArgumentException("无效的 Token");
    }
}

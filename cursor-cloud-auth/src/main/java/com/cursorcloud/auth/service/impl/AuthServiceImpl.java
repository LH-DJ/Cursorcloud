package com.cursorcloud.auth.service.impl;

import com.cursorcloud.auth.service.AuthService;
import com.cursorcloud.auth.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 認證服務實現類
 *
 * @author cursorcloud
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final StringRedisTemplate redisTemplate;
    private final RestTemplate restTemplate;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    public AuthServiceImpl(StringRedisTemplate redisTemplate, RestTemplate restTemplate) {
        this.redisTemplate = redisTemplate;
        this.restTemplate = restTemplate;
    }

    @Override
    public Map<String, Object> login(String username, String password) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 調用用戶服務驗證用戶
            String userServiceUrl = "http://cursor-cloud-user/user/check-username?username=" + username;
            Map<String, Object> userResponse = restTemplate.getForObject(userServiceUrl, Map.class);

            if (userResponse == null || !(Boolean) userResponse.get("exists")) {
                result.put("success", false);
                result.put("message", "用戶名或密碼錯誤");
                return result;
            }

            // 生成 JWT token
            String token = JwtUtil.generateToken(username);
            String refreshToken = JwtUtil.generateToken(username + "_refresh");

            // 將 token 存儲到 Redis
            redisTemplate.opsForValue().set("token:" + username, token, jwtExpiration, TimeUnit.MILLISECONDS);
            redisTemplate.opsForValue().set("refresh_token:" + username, refreshToken, jwtExpiration * 2, TimeUnit.MILLISECONDS);

            result.put("success", true);
            result.put("token", token);
            result.put("refreshToken", refreshToken);
            result.put("expiresIn", jwtExpiration);
            result.put("tokenType", "Bearer");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "登錄失敗：" + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> register(String username, String password, String email, String phone) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 調用用戶服務註冊用戶
            String userServiceUrl = "http://cursor-cloud-user/user/register";
            Map<String, Object> userData = new HashMap<>();
            userData.put("username", username);
            userData.put("password", password);
            userData.put("email", email);
            userData.put("phone", phone);

            Map<String, Object> userResponse = restTemplate.postForObject(userServiceUrl, userData, Map.class);

            if (userResponse != null && (Boolean) userResponse.get("success")) {
                result.put("success", true);
                result.put("message", "註冊成功");
                result.put("userId", userResponse.get("userId"));
            } else {
                result.put("success", false);
                result.put("message", userResponse != null ? userResponse.get("message") : "註冊失敗");
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "註冊失敗：" + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> refreshToken(String refreshToken) {
        Map<String, Object> result = new HashMap<>();

        try {
            if (!JwtUtil.validateToken(refreshToken)) {
                result.put("success", false);
                result.put("message", "刷新令牌無效");
                return result;
            }

            String username = JwtUtil.getUserIdFromToken(refreshToken);
            if (username.endsWith("_refresh")) {
                username = username.substring(0, username.length() - 8);
            }

            // 生成新的 token
            String newToken = JwtUtil.generateToken(username);
            String newRefreshToken = JwtUtil.generateToken(username + "_refresh");

            // 更新 Redis 中的 token
            redisTemplate.opsForValue().set("token:" + username, newToken, jwtExpiration, TimeUnit.MILLISECONDS);
            redisTemplate.opsForValue().set("refresh_token:" + username, newRefreshToken, jwtExpiration * 2, TimeUnit.MILLISECONDS);

            result.put("success", true);
            result.put("token", newToken);
            result.put("refreshToken", newRefreshToken);
            result.put("expiresIn", jwtExpiration);
            result.put("tokenType", "Bearer");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "刷新令牌失敗：" + e.getMessage());
        }

        return result;
    }

    @Override
    public boolean logout(String token) {
        try {
            if (!JwtUtil.validateToken(token)) {
                return false;
            }

            String username = JwtUtil.getUserIdFromToken(token);
            
            // 從 Redis 中刪除 token
            redisTemplate.delete("token:" + username);
            redisTemplate.delete("refresh_token:" + username);

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean validateToken(String token) {
        try {
            if (!JwtUtil.validateToken(token)) {
                return false;
            }

            String username = JwtUtil.getUserIdFromToken(token);
            
            // 檢查 Redis 中是否存在該 token
            String storedToken = redisTemplate.opsForValue().get("token:" + username);
            return token.equals(storedToken);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Map<String, Object> getUserInfo(String token) {
        Map<String, Object> result = new HashMap<>();

        try {
            if (!validateToken(token)) {
                result.put("success", false);
                result.put("message", "Token 無效");
                return result;
            }

            String username = JwtUtil.getUserIdFromToken(token);
            
            // 調用用戶服務獲取用戶信息
            String userServiceUrl = "http://cursor-cloud-user/user/check-username?username=" + username;
            Map<String, Object> userResponse = restTemplate.getForObject(userServiceUrl, Map.class);

            if (userResponse != null && (Boolean) userResponse.get("exists")) {
                result.put("success", true);
                result.put("username", username);
                // 這裡可以添加更多用戶信息
            } else {
                result.put("success", false);
                result.put("message", "用戶不存在");
            }

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "獲取用戶信息失敗：" + e.getMessage());
        }

        return result;
    }
} 
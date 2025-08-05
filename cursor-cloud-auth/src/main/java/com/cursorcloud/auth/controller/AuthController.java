package com.cursorcloud.auth.controller;

import com.cursorcloud.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 認證控制器
 *
 * @author cursorcloud
 */
@Tag(name = "認證管理", description = "認證相關接口")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用戶登錄")
    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password) {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> loginResult = authService.login(username, password);
            result.put("success", true);
            result.put("data", loginResult);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "用戶註冊")
    @PostMapping("/register")
    public Map<String, Object> register(@RequestParam String username, 
                                      @RequestParam String password,
                                      @RequestParam(required = false) String email,
                                      @RequestParam(required = false) String phone) {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> registerResult = authService.register(username, password, email, phone);
            result.put("success", true);
            result.put("data", registerResult);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "刷新 Token")
    @PostMapping("/refresh")
    public Map<String, Object> refreshToken(@RequestParam String refreshToken) {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> refreshResult = authService.refreshToken(refreshToken);
            result.put("success", true);
            result.put("data", refreshResult);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "登出")
    @PostMapping("/logout")
    public Map<String, Object> logout(@RequestParam String token) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = authService.logout(token);
            result.put("success", success);
            result.put("message", success ? "登出成功" : "登出失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "驗證 Token")
    @PostMapping("/validate")
    public Map<String, Object> validateToken(@RequestParam String token) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean valid = authService.validateToken(token);
            result.put("success", true);
            result.put("valid", valid);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取用戶信息")
    @GetMapping("/user-info")
    public Map<String, Object> getUserInfo(@RequestParam String token) {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> userInfo = authService.getUserInfo(token);
            result.put("success", true);
            result.put("data", userInfo);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
} 
package com.cursorcloud.user.controller;

import com.cursorcloud.user.entity.User;
import com.cursorcloud.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用戶控制器
 *
 * @author cursorcloud
 */
@Tag(name = "用戶管理", description = "用戶相關接口")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "用戶註冊")
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = userService.register(user);
            result.put("success", success);
            result.put("message", success ? "註冊成功" : "註冊失敗");
            if (success) {
                result.put("userId", user.getId());
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取用戶信息")
    @GetMapping("/{userId}")
    public Map<String, Object> getUserInfo(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userService.getById(userId);
            if (user != null) {
                // 清除敏感信息
                user.setPassword(null);
                result.put("success", true);
                result.put("data", user);
            } else {
                result.put("success", false);
                result.put("message", "用戶不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "更新用戶信息")
    @PutMapping("/{userId}")
    public Map<String, Object> updateUserInfo(@PathVariable Long userId, @RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        try {
            user.setId(userId);
            boolean success = userService.updateUserInfo(user);
            result.put("success", success);
            result.put("message", success ? "更新成功" : "更新失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "修改密碼")
    @PostMapping("/{userId}/change-password")
    public Map<String, Object> changePassword(@PathVariable Long userId,
                                            @RequestParam String oldPassword,
                                            @RequestParam String newPassword) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = userService.changePassword(userId, oldPassword, newPassword);
            result.put("success", success);
            result.put("message", success ? "密碼修改成功" : "密碼修改失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "重置密碼")
    @PostMapping("/{userId}/reset-password")
    public Map<String, Object> resetPassword(@PathVariable Long userId,
                                           @RequestParam String newPassword) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = userService.resetPassword(userId, newPassword);
            result.put("success", success);
            result.put("message", success ? "密碼重置成功" : "密碼重置失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "檢查用戶名是否存在")
    @GetMapping("/check-username")
    public Map<String, Object> checkUsername(@RequestParam String username) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userService.findByUsername(username);
            result.put("exists", user != null);
            result.put("success", true);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "檢查郵箱是否存在")
    @GetMapping("/check-email")
    public Map<String, Object> checkEmail(@RequestParam String email) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userService.findByEmail(email);
            result.put("exists", user != null);
            result.put("success", true);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "檢查手機號是否存在")
    @GetMapping("/check-phone")
    public Map<String, Object> checkPhone(@RequestParam String phone) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userService.findByPhone(phone);
            result.put("exists", user != null);
            result.put("success", true);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
} 
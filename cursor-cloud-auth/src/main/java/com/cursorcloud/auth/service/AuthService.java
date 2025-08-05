package com.cursorcloud.auth.service;

import java.util.Map;

/**
 * 認證服務接口
 *
 * @author cursorcloud
 */
public interface AuthService {

    /**
     * 用戶登錄
     */
    Map<String, Object> login(String username, String password);

    /**
     * 用戶註冊
     */
    Map<String, Object> register(String username, String password, String email, String phone);

    /**
     * 刷新 Token
     */
    Map<String, Object> refreshToken(String refreshToken);

    /**
     * 用戶登出
     */
    boolean logout(String token);

    /**
     * 驗證 Token
     */
    boolean validateToken(String token);

    /**
     * 獲取用戶信息
     */
    Map<String, Object> getUserInfo(String token);
} 
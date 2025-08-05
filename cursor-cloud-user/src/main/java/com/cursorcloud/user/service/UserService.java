package com.cursorcloud.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cursorcloud.user.entity.User;

/**
 * 用戶服務接口
 *
 * @author cursorcloud
 */
public interface UserService extends IService<User> {

    /**
     * 根據用戶名查詢用戶
     */
    User findByUsername(String username);

    /**
     * 根據郵箱查詢用戶
     */
    User findByEmail(String email);

    /**
     * 根據手機號查詢用戶
     */
    User findByPhone(String phone);

    /**
     * 註冊用戶
     */
    boolean register(User user);

    /**
     * 更新用戶信息
     */
    boolean updateUserInfo(User user);

    /**
     * 修改密碼
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 重置密碼
     */
    boolean resetPassword(Long userId, String newPassword);
} 
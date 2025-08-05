package com.cursorcloud.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cursorcloud.user.entity.User;
import com.cursorcloud.user.mapper.UserMapper;
import com.cursorcloud.user.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 用戶服務實現類
 *
 * @author cursorcloud
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User findByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return getOne(wrapper);
    }

    @Override
    public User findByEmail(String email) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        return getOne(wrapper);
    }

    @Override
    public User findByPhone(String phone) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone);
        return getOne(wrapper);
    }

    @Override
    public boolean register(User user) {
        // 檢查用戶名是否已存在
        if (findByUsername(user.getUsername()) != null) {
            throw new RuntimeException("用戶名已存在");
        }

        // 檢查郵箱是否已存在
        if (StringUtils.hasText(user.getEmail()) && findByEmail(user.getEmail()) != null) {
            throw new RuntimeException("郵箱已存在");
        }

        // 檢查手機號是否已存在
        if (StringUtils.hasText(user.getPhone()) && findByPhone(user.getPhone()) != null) {
            throw new RuntimeException("手機號已存在");
        }

        // 加密密碼
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        user.setUserType(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        return save(user);
    }

    @Override
    public boolean updateUserInfo(User user) {
        User existingUser = getById(user.getId());
        if (existingUser == null) {
            throw new RuntimeException("用戶不存在");
        }

        // 檢查郵箱是否被其他用戶使用
        if (StringUtils.hasText(user.getEmail())) {
            User userWithEmail = findByEmail(user.getEmail());
            if (userWithEmail != null && !userWithEmail.getId().equals(user.getId())) {
                throw new RuntimeException("郵箱已被其他用戶使用");
            }
        }

        // 檢查手機號是否被其他用戶使用
        if (StringUtils.hasText(user.getPhone())) {
            User userWithPhone = findByPhone(user.getPhone());
            if (userWithPhone != null && !userWithPhone.getId().equals(user.getId())) {
                throw new RuntimeException("手機號已被其他用戶使用");
            }
        }

        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }

    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用戶不存在");
        }

        // 驗證舊密碼
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("舊密碼錯誤");
        }

        // 更新密碼
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }

    @Override
    public boolean resetPassword(Long userId, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用戶不存在");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }
} 
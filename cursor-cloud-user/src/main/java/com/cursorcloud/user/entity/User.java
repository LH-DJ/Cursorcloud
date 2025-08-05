package com.cursorcloud.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用戶實體類
 *
 * @author cursorcloud
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("user")
public class User {

    /**
     * 主鍵ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用戶名
     */
    private String username;

    /**
     * 密碼
     */
    private String password;

    /**
     * 郵箱
     */
    private String email;

    /**
     * 手機號
     */
    private String phone;

    /**
     * 昵稱
     */
    private String nickname;

    /**
     * 頭像
     */
    private String avatar;

    /**
     * 狀態：0-禁用，1-啟用
     */
    private Integer status;

    /**
     * 用戶類型：1-普通用戶，2-VIP用戶，3-管理員
     */
    private Integer userType;

    /**
     * 最後登錄時間
     */
    private LocalDateTime lastLoginTime;

    /**
     * 創建時間
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新時間
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 邏輯刪除標記：0-未刪除，1-已刪除
     */
    @TableLogic
    private Integer deleted;
} 
package com.cursorcloud.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 返回狀態碼
 *
 * @author cursorcloud
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失敗"),
    VALIDATE_FAILED(404, "參數檢驗失敗"),
    UNAUTHORIZED(401, "暫未登錄或token已經過期"),
    FORBIDDEN(403, "沒有相關權限"),
    
    // 用戶相關 1000-1999
    USER_NOT_FOUND(1000, "用戶不存在"),
    USERNAME_OR_PASSWORD_ERROR(1001, "用戶名或密碼錯誤"),
    USER_ALREADY_EXISTS(1002, "用戶已存在"),
    USER_ACCOUNT_DISABLED(1003, "用戶賬戶已被禁用"),
    
    // 商品相關 2000-2999
    PRODUCT_NOT_FOUND(2000, "商品不存在"),
    PRODUCT_STOCK_INSUFFICIENT(2001, "商品庫存不足"),
    PRODUCT_ALREADY_EXISTS(2002, "商品已存在"),
    
    // 訂單相關 3000-3999
    ORDER_NOT_FOUND(3000, "訂單不存在"),
    ORDER_STATUS_ERROR(3001, "訂單狀態錯誤"),
    ORDER_CREATE_FAILED(3002, "訂單創建失敗"),
    
    // 支付相關 4000-4999
    PAYMENT_FAILED(4000, "支付失敗"),
    PAYMENT_AMOUNT_ERROR(4001, "支付金額錯誤"),
    PAYMENT_ORDER_NOT_FOUND(4002, "支付訂單不存在"),
    
    // 文件相關 5000-5999
    FILE_UPLOAD_FAILED(5000, "文件上傳失敗"),
    FILE_NOT_FOUND(5001, "文件不存在"),
    FILE_SIZE_EXCEEDED(5002, "文件大小超限"),
    FILE_TYPE_NOT_ALLOWED(5003, "文件類型不允許"),
    
    // 系統相關 9000-9999
    SYSTEM_ERROR(9000, "系統錯誤"),
    SERVICE_UNAVAILABLE(9001, "服務不可用"),
    GATEWAY_ERROR(9002, "網關錯誤"),
    CONFIG_ERROR(9003, "配置錯誤");

    private final Integer code;
    private final String message;
} 
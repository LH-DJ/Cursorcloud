package com.cursorcloud.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 註冊請求DTO
 *
 * @author cursorcloud
 */
@Data
@Schema(description = "註冊請求")
public class RegisterRequest {

    @Schema(description = "用戶名", example = "admin")
    @NotBlank(message = "用戶名不能為空")
    private String username;

    @Schema(description = "密碼", example = "123456")
    @NotBlank(message = "密碼不能為空")
    private String password;

    @Schema(description = "郵箱", example = "admin@example.com")
    @Email(message = "郵箱格式不正確")
    private String email;

    @Schema(description = "手機號", example = "13800138000")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手機號格式不正確")
    private String phone;
} 
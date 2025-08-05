package com.cursorcloud.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 登錄請求DTO
 *
 * @author cursorcloud
 */
@Data
@Schema(description = "登錄請求")
public class LoginRequest {

    @Schema(description = "用戶名", example = "admin")
    @NotBlank(message = "用戶名不能為空")
    private String username;

    @Schema(description = "密碼", example = "123456")
    @NotBlank(message = "密碼不能為空")
    private String password;
} 
package com.cursorcloud.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登錄響應DTO
 *
 * @author cursorcloud
 */
@Data
@Schema(description = "登錄響應")
public class LoginResponse {

    @Schema(description = "訪問令牌")
    private String accessToken;

    @Schema(description = "刷新令牌")
    private String refreshToken;

    @Schema(description = "令牌類型", example = "Bearer")
    private String tokenType = "Bearer";

    @Schema(description = "過期時間（秒）", example = "3600")
    private Long expiresIn;

    @Schema(description = "用戶信息")
    private UserInfo userInfo;

    @Data
    @Schema(description = "用戶信息")
    public static class UserInfo {
        @Schema(description = "用戶ID")
        private Long id;

        @Schema(description = "用戶名")
        private String username;

        @Schema(description = "郵箱")
        private String email;

        @Schema(description = "手機號")
        private String phone;
    }
} 
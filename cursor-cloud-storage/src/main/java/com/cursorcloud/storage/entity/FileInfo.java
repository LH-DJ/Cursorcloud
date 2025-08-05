package com.cursorcloud.storage.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 文件信息實體類
 *
 * @author cursorcloud
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("file_info")
public class FileInfo {

    /**
     * 主鍵ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 原始文件名
     */
    private String originalFileName;

    /**
     * 文件路徑
     */
    private String filePath;

    /**
     * 文件URL
     */
    private String fileUrl;

    /**
     * 文件大小（字節）
     */
    private Long fileSize;

    /**
     * 文件類型
     */
    private String fileType;

    /**
     * 文件MD5
     */
    private String fileMd5;

    /**
     * 存儲桶名稱
     */
    private String bucketName;

    /**
     * 對象名稱
     */
    private String objectName;

    /**
     * 上傳用戶ID
     */
    private Long uploadUserId;

    /**
     * 文件狀態：0-待處理，1-處理完成，2-處理失敗
     */
    private Integer status;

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
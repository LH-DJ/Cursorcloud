package com.cursorcloud.storage.service;

import lombok.Data;

/**
 * 文件統計信息
 *
 * @author cursorcloud
 */
@Data
public class FileStatistics {

    /**
     * 總文件數
     */
    private Long totalFiles;

    /**
     * 總文件大小（字節）
     */
    private Long totalSize;

    /**
     * 圖片文件數
     */
    private Long imageFiles;

    /**
     * 文檔文件數
     */
    private Long documentFiles;

    /**
     * 視頻文件數
     */
    private Long videoFiles;

    /**
     * 其他文件數
     */
    private Long otherFiles;

    /**
     * 本月上傳文件數
     */
    private Long monthlyUploads;

    /**
     * 本月上傳大小（字節）
     */
    private Long monthlySize;
} 
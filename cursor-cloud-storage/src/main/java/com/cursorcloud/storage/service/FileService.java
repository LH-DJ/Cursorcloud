package com.cursorcloud.storage.service;

import com.cursorcloud.storage.entity.FileInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件服務接口
 *
 * @author cursorcloud
 */
public interface FileService {

    /**
     * 上傳文件
     */
    FileInfo uploadFile(MultipartFile file, Long userId);

    /**
     * 下載文件
     */
    byte[] downloadFile(String objectName);

    /**
     * 刪除文件
     */
    boolean deleteFile(String objectName);

    /**
     * 獲取文件信息
     */
    FileInfo getFileInfo(Long fileId);

    /**
     * 根據用戶ID獲取文件列表
     */
    List<FileInfo> getFilesByUserId(Long userId);

    /**
     * 檢查文件是否存在
     */
    boolean fileExists(String objectName);

    /**
     * 獲取文件URL
     */
    String getFileUrl(String objectName);

    /**
     * 批量刪除文件
     */
    boolean batchDeleteFiles(List<String> objectNames);

    /**
     * 獲取文件統計信息
     */
    FileStatistics getFileStatistics(Long userId);
} 
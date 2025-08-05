package com.cursorcloud.storage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cursorcloud.storage.entity.FileInfo;
import com.cursorcloud.storage.mapper.FileInfoMapper;
import com.cursorcloud.storage.service.FileService;
import com.cursorcloud.storage.service.FileStatistics;
import io.minio.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 文件服務實現類
 *
 * @author cursorcloud
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl extends ServiceImpl<FileInfoMapper, FileInfo> implements FileService {

    private final MinioClient minioClient;

    @Value("${minio.bucket}")
    private String bucketName;

    @Value("${minio.endpoint}")
    private String endpoint;

    @Override
    @Transactional
    public FileInfo uploadFile(MultipartFile file, Long userId) {
        try {
            // 生成唯一文件名
            String originalFileName = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalFileName);
            String fileName = UUID.randomUUID().toString() + fileExtension;
            String objectName = "files/" + fileName;

            // 計算文件MD5
            String fileMd5 = DigestUtils.md5DigestAsHex(file.getBytes());

            // 檢查文件是否已存在
            FileInfo existingFile = getByMd5(fileMd5);
            if (existingFile != null) {
                log.info("文件已存在，返回現有文件信息: {}", existingFile.getFileName());
                return existingFile;
            }

            // 上傳到MinIO
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );

            // 保存文件信息到數據庫
            FileInfo fileInfo = new FileInfo();
            fileInfo.setFileName(fileName);
            fileInfo.setOriginalFileName(originalFileName);
            fileInfo.setFilePath(objectName);
            fileInfo.setFileUrl(getFileUrl(objectName));
            fileInfo.setFileSize(file.getSize());
            fileInfo.setFileType(file.getContentType());
            fileInfo.setFileMd5(fileMd5);
            fileInfo.setBucketName(bucketName);
            fileInfo.setObjectName(objectName);
            fileInfo.setUploadUserId(userId);
            fileInfo.setStatus(1);
            fileInfo.setCreateTime(LocalDateTime.now());
            fileInfo.setUpdateTime(LocalDateTime.now());

            save(fileInfo);
            log.info("文件上傳成功: {}", fileName);
            return fileInfo;

        } catch (Exception e) {
            log.error("文件上傳失敗", e);
            throw new RuntimeException("文件上傳失敗: " + e.getMessage());
        }
    }

    @Override
    public byte[] downloadFile(String objectName) {
        try {
            GetObjectResponse response = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );

            return response.readAllBytes();
        } catch (Exception e) {
            log.error("文件下載失敗: {}", objectName, e);
            throw new RuntimeException("文件下載失敗: " + e.getMessage());
        }
    }

    @Override
    public boolean deleteFile(String objectName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );

            // 從數據庫中刪除文件信息
            LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(FileInfo::getObjectName, objectName);
            remove(wrapper);

            log.info("文件刪除成功: {}", objectName);
            return true;
        } catch (Exception e) {
            log.error("文件刪除失敗: {}", objectName, e);
            return false;
        }
    }

    @Override
    public FileInfo getFileInfo(Long fileId) {
        return getById(fileId);
    }

    @Override
    public List<FileInfo> getFilesByUserId(Long userId) {
        LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileInfo::getUploadUserId, userId)
                .orderByDesc(FileInfo::getCreateTime);
        return list(wrapper);
    }

    @Override
    public boolean fileExists(String objectName) {
        try {
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getFileUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectName)
                            .expiry(7, java.util.concurrent.TimeUnit.DAYS)
                            .build()
            );
        } catch (Exception e) {
            log.error("生成文件URL失敗: {}", objectName, e);
            return null;
        }
    }

    @Override
    public boolean batchDeleteFiles(List<String> objectNames) {
        try {
            for (String objectName : objectNames) {
                deleteFile(objectName);
            }
            return true;
        } catch (Exception e) {
            log.error("批量刪除文件失敗", e);
            return false;
        }
    }

    @Override
    public FileStatistics getFileStatistics(Long userId) {
        FileStatistics statistics = new FileStatistics();

        // 獲取用戶的所有文件
        List<FileInfo> files = getFilesByUserId(userId);

        statistics.setTotalFiles((long) files.size());
        statistics.setTotalSize(files.stream().mapToLong(FileInfo::getFileSize).sum());

        // 按文件類型統計
        statistics.setImageFiles(files.stream()
                .filter(f -> f.getFileType() != null && f.getFileType().startsWith("image/"))
                .count());
        statistics.setDocumentFiles(files.stream()
                .filter(f -> f.getFileType() != null && f.getFileType().startsWith("application/"))
                .count());
        statistics.setVideoFiles(files.stream()
                .filter(f -> f.getFileType() != null && f.getFileType().startsWith("video/"))
                .count());
        statistics.setOtherFiles(statistics.getTotalFiles() - statistics.getImageFiles() 
                - statistics.getDocumentFiles() - statistics.getVideoFiles());

        // 本月統計
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        List<FileInfo> monthlyFiles = files.stream()
                .filter(f -> f.getCreateTime().isAfter(startOfMonth))
                .toList();

        statistics.setMonthlyUploads((long) monthlyFiles.size());
        statistics.setMonthlySize(monthlyFiles.stream().mapToLong(FileInfo::getFileSize).sum());

        return statistics;
    }

    /**
     * 根據MD5獲取文件信息
     */
    private FileInfo getByMd5(String fileMd5) {
        LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileInfo::getFileMd5, fileMd5);
        return getOne(wrapper);
    }

    /**
     * 獲取文件擴展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }
} 
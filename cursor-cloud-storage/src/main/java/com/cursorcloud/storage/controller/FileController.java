package com.cursorcloud.storage.controller;

import com.cursorcloud.storage.entity.FileInfo;
import com.cursorcloud.storage.service.FileService;
import com.cursorcloud.storage.service.FileStatistics;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件控制器
 *
 * @author cursorcloud
 */
@Tag(name = "文件管理", description = "文件上傳下載相關接口")
@RestController
@RequestMapping("/storage")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @Operation(summary = "上傳文件")
    @PostMapping("/upload")
    public Map<String, Object> uploadFile(@RequestParam("file") MultipartFile file,
                                         @RequestParam("userId") Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            FileInfo fileInfo = fileService.uploadFile(file, userId);
            result.put("success", true);
            result.put("message", "文件上傳成功");
            result.put("data", fileInfo);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "下載文件")
    @GetMapping("/download/{fileId}")
    public ResponseEntity<ByteArrayResource> downloadFile(@PathVariable Long fileId) {
        try {
            FileInfo fileInfo = fileService.getFileInfo(fileId);
            if (fileInfo == null) {
                return ResponseEntity.notFound().build();
            }

            byte[] fileData = fileService.downloadFile(fileInfo.getObjectName());
            ByteArrayResource resource = new ByteArrayResource(fileData);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileInfo.getOriginalFileName() + "\"")
                    .contentType(MediaType.parseMediaType(fileInfo.getFileType()))
                    .contentLength(fileData.length)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "刪除文件")
    @DeleteMapping("/{fileId}")
    public Map<String, Object> deleteFile(@PathVariable Long fileId) {
        Map<String, Object> result = new HashMap<>();
        try {
            FileInfo fileInfo = fileService.getFileInfo(fileId);
            if (fileInfo == null) {
                result.put("success", false);
                result.put("message", "文件不存在");
                return result;
            }

            boolean success = fileService.deleteFile(fileInfo.getObjectName());
            result.put("success", success);
            result.put("message", success ? "文件刪除成功" : "文件刪除失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取文件信息")
    @GetMapping("/{fileId}")
    public Map<String, Object> getFileInfo(@PathVariable Long fileId) {
        Map<String, Object> result = new HashMap<>();
        try {
            FileInfo fileInfo = fileService.getFileInfo(fileId);
            if (fileInfo != null) {
                result.put("success", true);
                result.put("data", fileInfo);
            } else {
                result.put("success", false);
                result.put("message", "文件不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取用戶文件列表")
    @GetMapping("/user/{userId}")
    public Map<String, Object> getUserFiles(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<FileInfo> files = fileService.getFilesByUserId(userId);
            result.put("success", true);
            result.put("data", files);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取文件統計信息")
    @GetMapping("/statistics/{userId}")
    public Map<String, Object> getFileStatistics(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            FileStatistics statistics = fileService.getFileStatistics(userId);
            result.put("success", true);
            result.put("data", statistics);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "檢查文件是否存在")
    @GetMapping("/exists/{fileId}")
    public Map<String, Object> checkFileExists(@PathVariable Long fileId) {
        Map<String, Object> result = new HashMap<>();
        try {
            FileInfo fileInfo = fileService.getFileInfo(fileId);
            if (fileInfo != null) {
                boolean exists = fileService.fileExists(fileInfo.getObjectName());
                result.put("success", true);
                result.put("exists", exists);
            } else {
                result.put("success", false);
                result.put("message", "文件不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取文件URL")
    @GetMapping("/url/{fileId}")
    public Map<String, Object> getFileUrl(@PathVariable Long fileId) {
        Map<String, Object> result = new HashMap<>();
        try {
            FileInfo fileInfo = fileService.getFileInfo(fileId);
            if (fileInfo != null) {
                String url = fileService.getFileUrl(fileInfo.getObjectName());
                result.put("success", true);
                result.put("url", url);
            } else {
                result.put("success", false);
                result.put("message", "文件不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "批量刪除文件")
    @DeleteMapping("/batch")
    public Map<String, Object> batchDeleteFiles(@RequestBody List<Long> fileIds) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<String> objectNames = fileIds.stream()
                    .map(fileId -> {
                        FileInfo fileInfo = fileService.getFileInfo(fileId);
                        return fileInfo != null ? fileInfo.getObjectName() : null;
                    })
                    .filter(objectName -> objectName != null)
                    .toList();

            boolean success = fileService.batchDeleteFiles(objectNames);
            result.put("success", success);
            result.put("message", success ? "批量刪除成功" : "批量刪除失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
} 
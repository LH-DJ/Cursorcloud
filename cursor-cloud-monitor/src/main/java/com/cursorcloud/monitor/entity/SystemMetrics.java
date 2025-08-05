package com.cursorcloud.monitor.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 系統指標實體類
 *
 * @author cursorcloud
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("system_metrics")
public class SystemMetrics {

    /**
     * 主鍵ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 服務名稱
     */
    private String serviceName;

    /**
     * 服務實例ID
     */
    private String instanceId;

    /**
     * CPU使用率
     */
    private Double cpuUsage;

    /**
     * 內存使用率
     */
    private Double memoryUsage;

    /**
     * 磁盤使用率
     */
    private Double diskUsage;

    /**
     * 網絡接收字節數
     */
    private Long networkRxBytes;

    /**
     * 網絡發送字節數
     */
    private Long networkTxBytes;

    /**
     * 線程數
     */
    private Integer threadCount;

    /**
     * 活躍線程數
     */
    private Integer activeThreadCount;

    /**
     * JVM堆內存使用量
     */
    private Long heapMemoryUsage;

    /**
     * JVM非堆內存使用量
     */
    private Long nonHeapMemoryUsage;

    /**
     * 請求數
     */
    private Long requestCount;

    /**
     * 錯誤數
     */
    private Long errorCount;

    /**
     * 平均響應時間（毫秒）
     */
    private Double avgResponseTime;

    /**
     * 最大響應時間（毫秒）
     */
    private Double maxResponseTime;

    /**
     * 最小響應時間（毫秒）
     */
    private Double minResponseTime;

    /**
     * 收集時間
     */
    private LocalDateTime collectTime;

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
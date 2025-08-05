package com.cursorcloud.monitor.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 告警記錄實體類
 *
 * @author cursorcloud
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("alert_record")
public class AlertRecord {

    /**
     * 主鍵ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 告警規則ID
     */
    private Long ruleId;

    /**
     * 服務名稱
     */
    private String serviceName;

    /**
     * 實例ID
     */
    private String instanceId;

    /**
     * 指標名稱
     */
    private String metricName;

    /**
     * 指標值
     */
    private Double metricValue;

    /**
     * 閾值
     */
    private Double threshold;

    /**
     * 告警級別：1-低，2-中，3-高，4-緊急
     */
    private Integer severity;

    /**
     * 告警消息
     */
    private String message;

    /**
     * 告警狀態：0-未處理，1-已處理，2-已忽略
     */
    private Integer status;

    /**
     * 處理人
     */
    private String handler;

    /**
     * 處理時間
     */
    private LocalDateTime handleTime;

    /**
     * 處理備註
     */
    private String handleNote;

    /**
     * 告警時間
     */
    private LocalDateTime alertTime;

    /**
     * 恢復時間
     */
    private LocalDateTime recoveryTime;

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
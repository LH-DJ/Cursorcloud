package com.cursorcloud.monitor.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 告警規則實體類
 *
 * @author cursorcloud
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("alert_rule")
public class AlertRule {

    /**
     * 主鍵ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 規則名稱
     */
    private String ruleName;

    /**
     * 規則描述
     */
    private String description;

    /**
     * 服務名稱
     */
    private String serviceName;

    /**
     * 指標名稱
     */
    private String metricName;

    /**
     * 比較運算符：>, <, >=, <=, ==, !=
     */
    private String operator;

    /**
     * 閾值
     */
    private Double threshold;

    /**
     * 持續時間（秒）
     */
    private Integer duration;

    /**
     * 告警級別：1-低，2-中，3-高，4-緊急
     */
    private Integer severity;

    /**
     * 告警消息模板
     */
    private String messageTemplate;

    /**
     * 通知方式：email,sms,webhook
     */
    private String notifyChannels;

    /**
     * 通知接收人
     */
    private String notifyReceivers;

    /**
     * 規則狀態：0-禁用，1-啟用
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
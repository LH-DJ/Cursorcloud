package com.cursorcloud.monitor.service;

import com.cursorcloud.monitor.entity.AlertRecord;
import com.cursorcloud.monitor.entity.AlertRule;
import com.cursorcloud.monitor.entity.SystemMetrics;

import java.util.List;
import java.util.Map;

/**
 * 監控服務接口
 *
 * @author cursorcloud
 */
public interface MonitorService {

    /**
     * 收集系統指標
     */
    SystemMetrics collectSystemMetrics(String serviceName, String instanceId);

    /**
     * 保存系統指標
     */
    boolean saveSystemMetrics(SystemMetrics metrics);

    /**
     * 獲取服務指標歷史數據
     */
    List<SystemMetrics> getMetricsHistory(String serviceName, String instanceId, int hours);

    /**
     * 獲取服務實時指標
     */
    SystemMetrics getCurrentMetrics(String serviceName, String instanceId);

    /**
     * 獲取所有服務的實時指標
     */
    List<SystemMetrics> getAllCurrentMetrics();

    /**
     * 創建告警規則
     */
    boolean createAlertRule(AlertRule rule);

    /**
     * 更新告警規則
     */
    boolean updateAlertRule(AlertRule rule);

    /**
     * 刪除告警規則
     */
    boolean deleteAlertRule(Long ruleId);

    /**
     * 獲取告警規則列表
     */
    List<AlertRule> getAlertRules(String serviceName);

    /**
     * 啟用/禁用告警規則
     */
    boolean toggleAlertRule(Long ruleId, boolean enabled);

    /**
     * 檢查告警條件
     */
    void checkAlertConditions(SystemMetrics metrics);

    /**
     * 創建告警記錄
     */
    boolean createAlertRecord(AlertRecord record);

    /**
     * 處理告警
     */
    boolean handleAlert(Long alertId, String handler, String note);

    /**
     * 獲取未處理的告警
     */
    List<AlertRecord> getUnhandledAlerts();

    /**
     * 獲取告警統計信息
     */
    Map<String, Object> getAlertStatistics();

    /**
     * 獲取系統概覽信息
     */
    Map<String, Object> getSystemOverview();
} 
package com.cursorcloud.monitor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cursorcloud.monitor.entity.AlertRecord;
import com.cursorcloud.monitor.entity.AlertRule;
import com.cursorcloud.monitor.entity.SystemMetrics;
import com.cursorcloud.monitor.mapper.AlertRecordMapper;
import com.cursorcloud.monitor.mapper.AlertRuleMapper;
import com.cursorcloud.monitor.mapper.SystemMetricsMapper;
import com.cursorcloud.monitor.service.MonitorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.ThreadMXBean;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 監控服務實現類
 *
 * @author cursorcloud
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MonitorServiceImpl extends ServiceImpl<SystemMetricsMapper, SystemMetrics> implements MonitorService {

    private final AlertRuleMapper alertRuleMapper;
    private final AlertRecordMapper alertRecordMapper;

    @Override
    public SystemMetrics collectSystemMetrics(String serviceName, String instanceId) {
        SystemMetrics metrics = new SystemMetrics();
        metrics.setServiceName(serviceName);
        metrics.setInstanceId(instanceId);
        metrics.setCollectTime(LocalDateTime.now());

        // 收集JVM指標
        collectJvmMetrics(metrics);

        // 收集系統指標（模擬數據）
        collectSystemMetrics(metrics);

        // 收集應用指標（模擬數據）
        collectApplicationMetrics(metrics);

        return metrics;
    }

    @Override
    @Transactional
    public boolean saveSystemMetrics(SystemMetrics metrics) {
        try {
            save(metrics);
            // 檢查告警條件
            checkAlertConditions(metrics);
            return true;
        } catch (Exception e) {
            log.error("保存系統指標失敗", e);
            return false;
        }
    }

    @Override
    public List<SystemMetrics> getMetricsHistory(String serviceName, String instanceId, int hours) {
        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        LambdaQueryWrapper<SystemMetrics> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemMetrics::getServiceName, serviceName)
                .eq(SystemMetrics::getInstanceId, instanceId)
                .ge(SystemMetrics::getCollectTime, startTime)
                .orderByDesc(SystemMetrics::getCollectTime);
        return list(wrapper);
    }

    @Override
    public SystemMetrics getCurrentMetrics(String serviceName, String instanceId) {
        LambdaQueryWrapper<SystemMetrics> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemMetrics::getServiceName, serviceName)
                .eq(SystemMetrics::getInstanceId, instanceId)
                .orderByDesc(SystemMetrics::getCollectTime)
                .last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public List<SystemMetrics> getAllCurrentMetrics() {
        // 獲取所有服務的最新指標
        return baseMapper.selectList(null);
    }

    @Override
    @Transactional
    public boolean createAlertRule(AlertRule rule) {
        try {
            rule.setCreateTime(LocalDateTime.now());
            rule.setUpdateTime(LocalDateTime.now());
            return alertRuleMapper.insert(rule) > 0;
        } catch (Exception e) {
            log.error("創建告警規則失敗", e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean updateAlertRule(AlertRule rule) {
        try {
            rule.setUpdateTime(LocalDateTime.now());
            return alertRuleMapper.updateById(rule) > 0;
        } catch (Exception e) {
            log.error("更新告警規則失敗", e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean deleteAlertRule(Long ruleId) {
        try {
            return alertRuleMapper.deleteById(ruleId) > 0;
        } catch (Exception e) {
            log.error("刪除告警規則失敗", e);
            return false;
        }
    }

    @Override
    public List<AlertRule> getAlertRules(String serviceName) {
        LambdaQueryWrapper<AlertRule> wrapper = new LambdaQueryWrapper<>();
        if (serviceName != null) {
            wrapper.eq(AlertRule::getServiceName, serviceName);
        }
        wrapper.orderByDesc(AlertRule::getCreateTime);
        return alertRuleMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public boolean toggleAlertRule(Long ruleId, boolean enabled) {
        try {
            LambdaUpdateWrapper<AlertRule> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(AlertRule::getId, ruleId)
                    .set(AlertRule::getStatus, enabled ? 1 : 0)
                    .set(AlertRule::getUpdateTime, LocalDateTime.now());
            return alertRuleMapper.update(null, wrapper) > 0;
        } catch (Exception e) {
            log.error("切換告警規則狀態失敗", e);
            return false;
        }
    }

    @Override
    public void checkAlertConditions(SystemMetrics metrics) {
        // 獲取該服務的所有告警規則
        List<AlertRule> rules = getAlertRules(metrics.getServiceName());
        
        for (AlertRule rule : rules) {
            if (rule.getStatus() == 0) {
                continue; // 跳過禁用的規則
            }

            boolean shouldAlert = false;
            Double metricValue = getMetricValue(metrics, rule.getMetricName());

            if (metricValue != null) {
                switch (rule.getOperator()) {
                    case ">":
                        shouldAlert = metricValue > rule.getThreshold();
                        break;
                    case "<":
                        shouldAlert = metricValue < rule.getThreshold();
                        break;
                    case ">=":
                        shouldAlert = metricValue >= rule.getThreshold();
                        break;
                    case "<=":
                        shouldAlert = metricValue <= rule.getThreshold();
                        break;
                    case "==":
                        shouldAlert = metricValue.equals(rule.getThreshold());
                        break;
                    case "!=":
                        shouldAlert = !metricValue.equals(rule.getThreshold());
                        break;
                }
            }

            if (shouldAlert) {
                createAlertRecord(createAlertRecord(rule, metrics, metricValue));
            }
        }
    }

    @Override
    @Transactional
    public boolean createAlertRecord(AlertRecord record) {
        try {
            record.setAlertTime(LocalDateTime.now());
            record.setCreateTime(LocalDateTime.now());
            record.setUpdateTime(LocalDateTime.now());
            return alertRecordMapper.insert(record) > 0;
        } catch (Exception e) {
            log.error("創建告警記錄失敗", e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean handleAlert(Long alertId, String handler, String note) {
        try {
            LambdaUpdateWrapper<AlertRecord> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(AlertRecord::getId, alertId)
                    .set(AlertRecord::getStatus, 1)
                    .set(AlertRecord::getHandler, handler)
                    .set(AlertRecord::getHandleNote, note)
                    .set(AlertRecord::getHandleTime, LocalDateTime.now())
                    .set(AlertRecord::getUpdateTime, LocalDateTime.now());
            return alertRecordMapper.update(null, wrapper) > 0;
        } catch (Exception e) {
            log.error("處理告警失敗", e);
            return false;
        }
    }

    @Override
    public List<AlertRecord> getUnhandledAlerts() {
        LambdaQueryWrapper<AlertRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlertRecord::getStatus, 0)
                .orderByDesc(AlertRecord::getAlertTime);
        return alertRecordMapper.selectList(wrapper);
    }

    @Override
    public Map<String, Object> getAlertStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 統計各級別告警數量
        LambdaQueryWrapper<AlertRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlertRecord::getStatus, 0);
        List<AlertRecord> unhandledAlerts = alertRecordMapper.selectList(wrapper);
        
        statistics.put("totalUnhandled", unhandledAlerts.size());
        statistics.put("criticalAlerts", unhandledAlerts.stream().filter(a -> a.getSeverity() == 4).count());
        statistics.put("highAlerts", unhandledAlerts.stream().filter(a -> a.getSeverity() == 3).count());
        statistics.put("mediumAlerts", unhandledAlerts.stream().filter(a -> a.getSeverity() == 2).count());
        statistics.put("lowAlerts", unhandledAlerts.stream().filter(a -> a.getSeverity() == 1).count());
        
        return statistics;
    }

    @Override
    public Map<String, Object> getSystemOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        // 獲取所有服務的最新指標
        List<SystemMetrics> allMetrics = getAllCurrentMetrics();
        
        overview.put("totalServices", allMetrics.size());
        overview.put("healthyServices", allMetrics.stream().filter(m -> m.getCpuUsage() < 80).count());
        overview.put("warningServices", allMetrics.stream().filter(m -> m.getCpuUsage() >= 80 && m.getCpuUsage() < 90).count());
        overview.put("criticalServices", allMetrics.stream().filter(m -> m.getCpuUsage() >= 90).count());
        
        // 計算平均CPU和內存使用率
        double avgCpuUsage = allMetrics.stream().mapToDouble(SystemMetrics::getCpuUsage).average().orElse(0.0);
        double avgMemoryUsage = allMetrics.stream().mapToDouble(SystemMetrics::getMemoryUsage).average().orElse(0.0);
        
        overview.put("avgCpuUsage", avgCpuUsage);
        overview.put("avgMemoryUsage", avgMemoryUsage);
        
        return overview;
    }

    /**
     * 收集JVM指標
     */
    private void collectJvmMetrics(SystemMetrics metrics) {
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();

        // 堆內存使用量
        long heapUsed = memoryBean.getHeapMemoryUsage().getUsed();
        long heapMax = memoryBean.getHeapMemoryUsage().getMax();
        metrics.setHeapMemoryUsage(heapUsed);
        metrics.setMemoryUsage((double) heapUsed / heapMax * 100);

        // 非堆內存使用量
        long nonHeapUsed = memoryBean.getNonHeapMemoryUsage().getUsed();
        metrics.setNonHeapMemoryUsage(nonHeapUsed);

        // 線程信息
        metrics.setThreadCount(threadBean.getThreadCount());
        metrics.setActiveThreadCount(threadBean.getDaemonThreadCount());
    }

    /**
     * 收集系統指標（模擬數據）
     */
    private void collectSystemMetrics(SystemMetrics metrics) {
        // 模擬CPU使用率
        metrics.setCpuUsage(Math.random() * 100);
        
        // 模擬磁盤使用率
        metrics.setDiskUsage(Math.random() * 100);
        
        // 模擬網絡指標
        metrics.setNetworkRxBytes((long) (Math.random() * 1000000));
        metrics.setNetworkTxBytes((long) (Math.random() * 1000000));
    }

    /**
     * 收集應用指標（模擬數據）
     */
    private void collectApplicationMetrics(SystemMetrics metrics) {
        // 模擬請求數
        metrics.setRequestCount((long) (Math.random() * 1000));
        
        // 模擬錯誤數
        metrics.setErrorCount((long) (Math.random() * 100));
        
        // 模擬響應時間
        metrics.setAvgResponseTime(Math.random() * 1000);
        metrics.setMaxResponseTime(Math.random() * 2000);
        metrics.setMinResponseTime(Math.random() * 100);
    }

    /**
     * 根據指標名稱獲取對應的值
     */
    private Double getMetricValue(SystemMetrics metrics, String metricName) {
        switch (metricName) {
            case "cpuUsage":
                return metrics.getCpuUsage();
            case "memoryUsage":
                return metrics.getMemoryUsage();
            case "diskUsage":
                return metrics.getDiskUsage();
            case "requestCount":
                return metrics.getRequestCount().doubleValue();
            case "errorCount":
                return metrics.getErrorCount().doubleValue();
            case "avgResponseTime":
                return metrics.getAvgResponseTime();
            default:
                return null;
        }
    }

    /**
     * 創建告警記錄
     */
    private AlertRecord createAlertRecord(AlertRule rule, SystemMetrics metrics, Double metricValue) {
        AlertRecord record = new AlertRecord();
        record.setRuleId(rule.getId());
        record.setServiceName(metrics.getServiceName());
        record.setInstanceId(metrics.getInstanceId());
        record.setMetricName(rule.getMetricName());
        record.setMetricValue(metricValue);
        record.setThreshold(rule.getThreshold());
        record.setSeverity(rule.getSeverity());
        record.setStatus(0);
        
        // 生成告警消息
        String message = rule.getMessageTemplate()
                .replace("{serviceName}", metrics.getServiceName())
                .replace("{metricName}", rule.getMetricName())
                .replace("{metricValue}", String.valueOf(metricValue))
                .replace("{threshold}", String.valueOf(rule.getThreshold()));
        record.setMessage(message);
        
        return record;
    }
} 
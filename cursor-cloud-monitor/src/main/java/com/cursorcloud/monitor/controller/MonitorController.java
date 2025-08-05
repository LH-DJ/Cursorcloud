package com.cursorcloud.monitor.controller;

import com.cursorcloud.monitor.entity.AlertRecord;
import com.cursorcloud.monitor.entity.AlertRule;
import com.cursorcloud.monitor.entity.SystemMetrics;
import com.cursorcloud.monitor.service.MonitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 監控控制器
 *
 * @author cursorcloud
 */
@Tag(name = "系統監控", description = "系統監控相關接口")
@RestController
@RequestMapping("/monitor")
@RequiredArgsConstructor
public class MonitorController {

    private final MonitorService monitorService;

    @Operation(summary = "收集系統指標")
    @PostMapping("/metrics/collect")
    public Map<String, Object> collectMetrics(@RequestParam String serviceName,
                                             @RequestParam String instanceId) {
        Map<String, Object> result = new HashMap<>();
        try {
            SystemMetrics metrics = monitorService.collectSystemMetrics(serviceName, instanceId);
            boolean saved = monitorService.saveSystemMetrics(metrics);
            result.put("success", saved);
            result.put("message", saved ? "指標收集成功" : "指標保存失敗");
            result.put("data", metrics);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取服務實時指標")
    @GetMapping("/metrics/current")
    public Map<String, Object> getCurrentMetrics(@RequestParam String serviceName,
                                                @RequestParam String instanceId) {
        Map<String, Object> result = new HashMap<>();
        try {
            SystemMetrics metrics = monitorService.getCurrentMetrics(serviceName, instanceId);
            if (metrics != null) {
                result.put("success", true);
                result.put("data", metrics);
            } else {
                result.put("success", false);
                result.put("message", "未找到指標數據");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取服務指標歷史數據")
    @GetMapping("/metrics/history")
    public Map<String, Object> getMetricsHistory(@RequestParam String serviceName,
                                                @RequestParam String instanceId,
                                                @RequestParam(defaultValue = "24") int hours) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<SystemMetrics> metrics = monitorService.getMetricsHistory(serviceName, instanceId, hours);
            result.put("success", true);
            result.put("data", metrics);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取所有服務指標")
    @GetMapping("/metrics/all")
    public Map<String, Object> getAllMetrics() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<SystemMetrics> metrics = monitorService.getAllCurrentMetrics();
            result.put("success", true);
            result.put("data", metrics);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "創建告警規則")
    @PostMapping("/alert/rules")
    public Map<String, Object> createAlertRule(@RequestBody AlertRule rule) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = monitorService.createAlertRule(rule);
            result.put("success", success);
            result.put("message", success ? "告警規則創建成功" : "告警規則創建失敗");
            if (success) {
                result.put("ruleId", rule.getId());
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "更新告警規則")
    @PutMapping("/alert/rules/{ruleId}")
    public Map<String, Object> updateAlertRule(@PathVariable Long ruleId,
                                              @RequestBody AlertRule rule) {
        Map<String, Object> result = new HashMap<>();
        try {
            rule.setId(ruleId);
            boolean success = monitorService.updateAlertRule(rule);
            result.put("success", success);
            result.put("message", success ? "告警規則更新成功" : "告警規則更新失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "刪除告警規則")
    @DeleteMapping("/alert/rules/{ruleId}")
    public Map<String, Object> deleteAlertRule(@PathVariable Long ruleId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = monitorService.deleteAlertRule(ruleId);
            result.put("success", success);
            result.put("message", success ? "告警規則刪除成功" : "告警規則刪除失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取告警規則列表")
    @GetMapping("/alert/rules")
    public Map<String, Object> getAlertRules(@RequestParam(required = false) String serviceName) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<AlertRule> rules = monitorService.getAlertRules(serviceName);
            result.put("success", true);
            result.put("data", rules);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "啟用/禁用告警規則")
    @PostMapping("/alert/rules/{ruleId}/toggle")
    public Map<String, Object> toggleAlertRule(@PathVariable Long ruleId,
                                              @RequestParam boolean enabled) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = monitorService.toggleAlertRule(ruleId, enabled);
            result.put("success", success);
            result.put("message", success ? "規則狀態更新成功" : "規則狀態更新失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取未處理告警")
    @GetMapping("/alert/unhandled")
    public Map<String, Object> getUnhandledAlerts() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<AlertRecord> alerts = monitorService.getUnhandledAlerts();
            result.put("success", true);
            result.put("data", alerts);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "處理告警")
    @PostMapping("/alert/{alertId}/handle")
    public Map<String, Object> handleAlert(@PathVariable Long alertId,
                                          @RequestParam String handler,
                                          @RequestParam(required = false) String note) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = monitorService.handleAlert(alertId, handler, note);
            result.put("success", success);
            result.put("message", success ? "告警處理成功" : "告警處理失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取告警統計")
    @GetMapping("/alert/statistics")
    public Map<String, Object> getAlertStatistics() {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> statistics = monitorService.getAlertStatistics();
            result.put("success", true);
            result.put("data", statistics);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取系統概覽")
    @GetMapping("/overview")
    public Map<String, Object> getSystemOverview() {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> overview = monitorService.getSystemOverview();
            result.put("success", true);
            result.put("data", overview);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
} 
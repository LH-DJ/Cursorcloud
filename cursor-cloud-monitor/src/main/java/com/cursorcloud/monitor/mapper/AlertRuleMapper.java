package com.cursorcloud.monitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cursorcloud.monitor.entity.AlertRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 告警規則 Mapper 接口
 *
 * @author cursorcloud
 */
@Mapper
public interface AlertRuleMapper extends BaseMapper<AlertRule> {
} 
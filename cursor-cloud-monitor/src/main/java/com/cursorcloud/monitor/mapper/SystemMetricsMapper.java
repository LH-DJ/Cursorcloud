package com.cursorcloud.monitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cursorcloud.monitor.entity.SystemMetrics;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系統指標 Mapper 接口
 *
 * @author cursorcloud
 */
@Mapper
public interface SystemMetricsMapper extends BaseMapper<SystemMetrics> {
} 
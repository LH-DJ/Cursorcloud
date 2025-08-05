package com.cursorcloud.monitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cursorcloud.monitor.entity.AlertRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 告警記錄 Mapper 接口
 *
 * @author cursorcloud
 */
@Mapper
public interface AlertRecordMapper extends BaseMapper<AlertRecord> {
} 
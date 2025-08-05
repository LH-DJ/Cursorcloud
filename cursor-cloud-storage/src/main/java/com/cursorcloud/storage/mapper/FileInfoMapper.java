package com.cursorcloud.storage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cursorcloud.storage.entity.FileInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文件信息 Mapper 接口
 *
 * @author cursorcloud
 */
@Mapper
public interface FileInfoMapper extends BaseMapper<FileInfo> {
} 
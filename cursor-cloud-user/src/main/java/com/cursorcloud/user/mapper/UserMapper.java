package com.cursorcloud.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cursorcloud.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用戶 Mapper 接口
 *
 * @author cursorcloud
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
} 
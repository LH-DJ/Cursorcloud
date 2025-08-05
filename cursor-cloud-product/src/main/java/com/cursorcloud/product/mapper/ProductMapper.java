package com.cursorcloud.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cursorcloud.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品 Mapper 接口
 *
 * @author cursorcloud
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
} 
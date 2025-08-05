package com.cursorcloud.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cursorcloud.product.entity.Product;

import java.util.List;

/**
 * 商品服務接口
 *
 * @author cursorcloud
 */
public interface ProductService extends IService<Product> {

    /**
     * 根據分類ID查詢商品列表
     */
    List<Product> findByCategoryId(Long categoryId);

    /**
     * 根據關鍵字搜索商品
     */
    List<Product> searchByKeyword(String keyword);

    /**
     * 獲取熱門商品
     */
    List<Product> getHotProducts(int limit);

    /**
     * 獲取推薦商品
     */
    List<Product> getRecommendedProducts(int limit);

    /**
     * 更新商品庫存
     */
    boolean updateStock(Long productId, Integer quantity);

    /**
     * 檢查商品庫存
     */
    boolean checkStock(Long productId, Integer quantity);

    /**
     * 增加商品銷量
     */
    boolean increaseSales(Long productId, Integer quantity);
} 
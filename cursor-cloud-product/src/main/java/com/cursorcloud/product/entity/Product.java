package com.cursorcloud.product.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品實體類
 *
 * @author cursorcloud
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("product")
public class Product {

    /**
     * 主鍵ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 商品名稱
     */
    private String name;

    /**
     * 商品描述
     */
    private String description;

    /**
     * 商品價格
     */
    private BigDecimal price;

    /**
     * 商品庫存
     */
    private Integer stock;

    /**
     * 商品圖片
     */
    private String image;

    /**
     * 商品分類ID
     */
    private Long categoryId;

    /**
     * 商品狀態：0-下架，1-上架
     */
    private Integer status;

    /**
     * 商品銷量
     */
    private Integer sales;

    /**
     * 商品評分
     */
    private BigDecimal rating;

    /**
     * 商品重量（克）
     */
    private Integer weight;

    /**
     * 商品品牌
     */
    private String brand;

    /**
     * 商品型號
     */
    private String model;

    /**
     * 創建時間
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新時間
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 邏輯刪除標記：0-未刪除，1-已刪除
     */
    @TableLogic
    private Integer deleted;
} 
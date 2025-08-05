package com.cursorcloud.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 訂單項實體類
 *
 * @author cursorcloud
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("order_item")
public class OrderItem {

    /**
     * 主鍵ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 訂單ID
     */
    private Long orderId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名稱
     */
    private String productName;

    /**
     * 商品圖片
     */
    private String productImage;

    /**
     * 商品單價
     */
    private BigDecimal price;

    /**
     * 購買數量
     */
    private Integer quantity;

    /**
     * 小計金額
     */
    private BigDecimal subtotal;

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
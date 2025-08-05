package com.cursorcloud.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 訂單實體類
 *
 * @author cursorcloud
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("`order`")
public class Order {

    /**
     * 主鍵ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 訂單號
     */
    private String orderNo;

    /**
     * 用戶ID
     */
    private Long userId;

    /**
     * 訂單總金額
     */
    private BigDecimal totalAmount;

    /**
     * 訂單狀態：0-待支付，1-已支付，2-已發貨，3-已完成，4-已取消
     */
    private Integer status;

    /**
     * 支付方式：1-支付寶，2-微信，3-銀行卡
     */
    private Integer paymentMethod;

    /**
     * 支付時間
     */
    private LocalDateTime paymentTime;

    /**
     * 發貨時間
     */
    private LocalDateTime shippingTime;

    /**
     * 完成時間
     */
    private LocalDateTime completionTime;

    /**
     * 收貨地址
     */
    private String shippingAddress;

    /**
     * 收貨人姓名
     */
    private String receiverName;

    /**
     * 收貨人電話
     */
    private String receiverPhone;

    /**
     * 訂單備註
     */
    private String remark;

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
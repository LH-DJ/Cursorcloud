-- CursorCloud 數據庫初始化腳本
-- 作者: cursorcloud
-- 版本: 1.0.0

-- 創建數據庫
CREATE DATABASE IF NOT EXISTS `cursor_cloud_user` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS `cursor_cloud_product` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS `cursor_cloud_order` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS `cursor_cloud_payment` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS `cursor_cloud_storage` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS `nacos_config` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用用戶數據庫
USE `cursor_cloud_user`;

-- 創建用戶表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL COMMENT '主鍵ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用戶名',
    `password` VARCHAR(100) NOT NULL COMMENT '密碼',
    `email` VARCHAR(100) COMMENT '郵箱',
    `phone` VARCHAR(20) COMMENT '手機號',
    `nickname` VARCHAR(50) COMMENT '昵稱',
    `avatar` VARCHAR(255) COMMENT '頭像',
    `status` TINYINT DEFAULT 1 COMMENT '狀態：0-禁用，1-啟用',
    `user_type` TINYINT DEFAULT 1 COMMENT '用戶類型：1-普通用戶，2-VIP用戶，3-管理員',
    `last_login_time` DATETIME COMMENT '最後登錄時間',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    `deleted` TINYINT DEFAULT 0 COMMENT '邏輯刪除標記：0-未刪除，1-已刪除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_email` (`email`),
    KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用戶表';

-- 使用商品數據庫
USE `cursor_cloud_product`;

-- 創建商品表
CREATE TABLE IF NOT EXISTS `product` (
    `id` BIGINT NOT NULL COMMENT '主鍵ID',
    `name` VARCHAR(200) NOT NULL COMMENT '商品名稱',
    `description` TEXT COMMENT '商品描述',
    `price` DECIMAL(10,2) NOT NULL COMMENT '商品價格',
    `stock` INT DEFAULT 0 COMMENT '商品庫存',
    `image` VARCHAR(255) COMMENT '商品圖片',
    `category_id` BIGINT COMMENT '商品分類ID',
    `status` TINYINT DEFAULT 1 COMMENT '商品狀態：0-下架，1-上架',
    `sales` INT DEFAULT 0 COMMENT '商品銷量',
    `rating` DECIMAL(3,2) DEFAULT 0.00 COMMENT '商品評分',
    `weight` INT COMMENT '商品重量（克）',
    `brand` VARCHAR(100) COMMENT '商品品牌',
    `model` VARCHAR(100) COMMENT '商品型號',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    `deleted` TINYINT DEFAULT 0 COMMENT '邏輯刪除標記：0-未刪除，1-已刪除',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_sales` (`sales`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- 使用訂單數據庫
USE `cursor_cloud_order`;

-- 創建訂單表
CREATE TABLE IF NOT EXISTS `order` (
    `id` BIGINT NOT NULL COMMENT '主鍵ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '訂單號',
    `user_id` BIGINT NOT NULL COMMENT '用戶ID',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '訂單總金額',
    `status` TINYINT DEFAULT 0 COMMENT '訂單狀態：0-待支付，1-已支付，2-已發貨，3-已完成，4-已取消',
    `payment_method` TINYINT COMMENT '支付方式：1-支付寶，2-微信，3-銀行卡',
    `payment_time` DATETIME COMMENT '支付時間',
    `shipping_time` DATETIME COMMENT '發貨時間',
    `completion_time` DATETIME COMMENT '完成時間',
    `shipping_address` TEXT COMMENT '收貨地址',
    `receiver_name` VARCHAR(50) COMMENT '收貨人姓名',
    `receiver_phone` VARCHAR(20) COMMENT '收貨人電話',
    `remark` VARCHAR(500) COMMENT '訂單備註',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    `deleted` TINYINT DEFAULT 0 COMMENT '邏輯刪除標記：0-未刪除，1-已刪除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='訂單表';

-- 創建訂單項表
CREATE TABLE IF NOT EXISTS `order_item` (
    `id` BIGINT NOT NULL COMMENT '主鍵ID',
    `order_id` BIGINT NOT NULL COMMENT '訂單ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(200) NOT NULL COMMENT '商品名稱',
    `product_image` VARCHAR(255) COMMENT '商品圖片',
    `price` DECIMAL(10,2) NOT NULL COMMENT '商品單價',
    `quantity` INT NOT NULL COMMENT '購買數量',
    `subtotal` DECIMAL(10,2) NOT NULL COMMENT '小計金額',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    `deleted` TINYINT DEFAULT 0 COMMENT '邏輯刪除標記：0-未刪除，1-已刪除',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='訂單項表';

-- 使用存儲數據庫
USE `cursor_cloud_storage`;

-- 創建文件信息表
CREATE TABLE IF NOT EXISTS `file_info` (
    `id` BIGINT NOT NULL COMMENT '主鍵ID',
    `file_name` VARCHAR(200) NOT NULL COMMENT '文件名',
    `original_file_name` VARCHAR(200) NOT NULL COMMENT '原始文件名',
    `file_path` VARCHAR(500) COMMENT '文件路徑',
    `file_url` VARCHAR(500) COMMENT '文件URL',
    `file_size` BIGINT COMMENT '文件大小（字節）',
    `file_type` VARCHAR(100) COMMENT '文件類型',
    `file_md5` VARCHAR(32) COMMENT '文件MD5',
    `bucket_name` VARCHAR(100) COMMENT '存儲桶名稱',
    `object_name` VARCHAR(500) COMMENT '對象名稱',
    `upload_user_id` BIGINT COMMENT '上傳用戶ID',
    `status` TINYINT DEFAULT 0 COMMENT '文件狀態：0-待處理，1-處理完成，2-處理失敗',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    `deleted` TINYINT DEFAULT 0 COMMENT '邏輯刪除標記：0-未刪除，1-已刪除',
    PRIMARY KEY (`id`),
    KEY `idx_upload_user_id` (`upload_user_id`),
    KEY `idx_file_md5` (`file_md5`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件信息表';

-- 使用監控數據庫
USE `cursor_cloud_monitor`;

-- 創建系統指標表
CREATE TABLE IF NOT EXISTS `system_metrics` (
    `id` BIGINT NOT NULL COMMENT '主鍵ID',
    `service_name` VARCHAR(100) NOT NULL COMMENT '服務名稱',
    `instance_id` VARCHAR(100) NOT NULL COMMENT '服務實例ID',
    `cpu_usage` DECIMAL(5,2) COMMENT 'CPU使用率',
    `memory_usage` DECIMAL(5,2) COMMENT '內存使用率',
    `disk_usage` DECIMAL(5,2) COMMENT '磁盤使用率',
    `network_rx_bytes` BIGINT COMMENT '網絡接收字節數',
    `network_tx_bytes` BIGINT COMMENT '網絡發送字節數',
    `thread_count` INT COMMENT '線程數',
    `active_thread_count` INT COMMENT '活躍線程數',
    `heap_memory_usage` BIGINT COMMENT 'JVM堆內存使用量',
    `non_heap_memory_usage` BIGINT COMMENT 'JVM非堆內存使用量',
    `request_count` BIGINT COMMENT '請求數',
    `error_count` BIGINT COMMENT '錯誤數',
    `avg_response_time` DECIMAL(10,2) COMMENT '平均響應時間（毫秒）',
    `max_response_time` DECIMAL(10,2) COMMENT '最大響應時間（毫秒）',
    `min_response_time` DECIMAL(10,2) COMMENT '最小響應時間（毫秒）',
    `collect_time` DATETIME COMMENT '收集時間',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    `deleted` TINYINT DEFAULT 0 COMMENT '邏輯刪除標記：0-未刪除，1-已刪除',
    PRIMARY KEY (`id`),
    KEY `idx_service_instance` (`service_name`, `instance_id`),
    KEY `idx_collect_time` (`collect_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系統指標表';

-- 創建告警規則表
CREATE TABLE IF NOT EXISTS `alert_rule` (
    `id` BIGINT NOT NULL COMMENT '主鍵ID',
    `rule_name` VARCHAR(100) NOT NULL COMMENT '規則名稱',
    `description` VARCHAR(500) COMMENT '規則描述',
    `service_name` VARCHAR(100) COMMENT '服務名稱',
    `metric_name` VARCHAR(100) NOT NULL COMMENT '指標名稱',
    `operator` VARCHAR(10) NOT NULL COMMENT '比較運算符：>, <, >=, <=, ==, !=',
    `threshold` DECIMAL(10,2) NOT NULL COMMENT '閾值',
    `duration` INT DEFAULT 0 COMMENT '持續時間（秒）',
    `severity` TINYINT DEFAULT 2 COMMENT '告警級別：1-低，2-中，3-高，4-緊急',
    `message_template` VARCHAR(500) COMMENT '告警消息模板',
    `notify_channels` VARCHAR(200) COMMENT '通知方式：email,sms,webhook',
    `notify_receivers` VARCHAR(500) COMMENT '通知接收人',
    `status` TINYINT DEFAULT 1 COMMENT '規則狀態：0-禁用，1-啟用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    `deleted` TINYINT DEFAULT 0 COMMENT '邏輯刪除標記：0-未刪除，1-已刪除',
    PRIMARY KEY (`id`),
    KEY `idx_service_name` (`service_name`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='告警規則表';

-- 創建告警記錄表
CREATE TABLE IF NOT EXISTS `alert_record` (
    `id` BIGINT NOT NULL COMMENT '主鍵ID',
    `rule_id` BIGINT COMMENT '告警規則ID',
    `service_name` VARCHAR(100) NOT NULL COMMENT '服務名稱',
    `instance_id` VARCHAR(100) COMMENT '實例ID',
    `metric_name` VARCHAR(100) NOT NULL COMMENT '指標名稱',
    `metric_value` DECIMAL(10,2) COMMENT '指標值',
    `threshold` DECIMAL(10,2) COMMENT '閾值',
    `severity` TINYINT DEFAULT 2 COMMENT '告警級別：1-低，2-中，3-高，4-緊急',
    `message` VARCHAR(500) COMMENT '告警消息',
    `status` TINYINT DEFAULT 0 COMMENT '告警狀態：0-未處理，1-已處理，2-已忽略',
    `handler` VARCHAR(100) COMMENT '處理人',
    `handle_time` DATETIME COMMENT '處理時間',
    `handle_note` VARCHAR(500) COMMENT '處理備註',
    `alert_time` DATETIME COMMENT '告警時間',
    `recovery_time` DATETIME COMMENT '恢復時間',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    `deleted` TINYINT DEFAULT 0 COMMENT '邏輯刪除標記：0-未刪除，1-已刪除',
    PRIMARY KEY (`id`),
    KEY `idx_service_instance` (`service_name`, `instance_id`),
    KEY `idx_status` (`status`),
    KEY `idx_alert_time` (`alert_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='告警記錄表';

-- 插入測試數據
USE `cursor_cloud_user`;
INSERT INTO `user` (`id`, `username`, `password`, `email`, `phone`, `nickname`, `status`, `user_type`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'admin@cursorcloud.com', '13800138000', '管理員', 1, 3),
(2, 'user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'user1@cursorcloud.com', '13800138001', '測試用戶1', 1, 1),
(3, 'user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'user2@cursorcloud.com', '13800138002', '測試用戶2', 1, 1);

USE `cursor_cloud_product`;
INSERT INTO `product` (`id`, `name`, `description`, `price`, `stock`, `image`, `category_id`, `status`, `brand`, `model`) VALUES
(1, 'iPhone 15 Pro', '蘋果最新旗艦手機', 8999.00, 100, 'https://example.com/iphone15.jpg', 1, 1, 'Apple', 'iPhone 15 Pro'),
(2, 'MacBook Pro 14', '專業級筆記本電腦', 14999.00, 50, 'https://example.com/macbook.jpg', 2, 1, 'Apple', 'MacBook Pro 14'),
(3, 'AirPods Pro', '無線降噪耳機', 1999.00, 200, 'https://example.com/airpods.jpg', 3, 1, 'Apple', 'AirPods Pro'),
(4, 'iPad Air', '輕薄平板電腦', 4799.00, 80, 'https://example.com/ipad.jpg', 2, 1, 'Apple', 'iPad Air'),
(5, 'Apple Watch', '智能手錶', 2999.00, 150, 'https://example.com/watch.jpg', 4, 1, 'Apple', 'Apple Watch Series 9'); 
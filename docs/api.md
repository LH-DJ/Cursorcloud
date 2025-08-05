# CursorCloud API文檔

## 概述

本文檔詳細描述了CursorCloud微服務項目的所有API接口，包括認證、用戶管理、商品管理、訂單管理、支付服務、文件存儲等模組的接口規範。

## 基礎信息

- **基礎URL**: `http://localhost:8080`
- **認證方式**: Bearer Token
- **數據格式**: JSON
- **字符編碼**: UTF-8

## 通用響應格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1640995200000
}
```

## 1. 認證服務 (Auth Service)

### 1.1 用戶登錄

**接口地址**: `POST /auth/login`

**請求參數**:
```json
{
  "username": "admin",
  "password": "123456"
}
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "userInfo": {
      "id": 1,
      "username": "admin",
      "email": "admin@example.com",
      "phone": "13800138000"
    }
  },
  "timestamp": 1640995200000
}
```

### 1.2 用戶註冊

**接口地址**: `POST /auth/register`

**請求參數**:
```json
{
  "username": "newuser",
  "password": "123456",
  "email": "newuser@example.com",
  "phone": "13800138001"
}
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null,
  "timestamp": 1640995200000
}
```

### 1.3 用戶登出

**接口地址**: `POST /auth/logout`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null,
  "timestamp": 1640995200000
}
```

### 1.4 刷新Token

**接口地址**: `POST /auth/refresh`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "userInfo": {
      "id": 1,
      "username": "admin",
      "email": "admin@example.com",
      "phone": "13800138000"
    }
  },
  "timestamp": 1640995200000
}
```

### 1.5 驗證Token

**接口地址**: `GET /auth/validate`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": true,
  "timestamp": 1640995200000
}
```

## 2. 用戶服務 (User Service)

### 2.1 獲取用戶信息

**接口地址**: `GET /user/info`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "admin",
    "email": "admin@example.com",
    "phone": "13800138000",
    "status": 1,
    "createTime": "2024-01-01 00:00:00",
    "updateTime": "2024-01-01 00:00:00"
  },
  "timestamp": 1640995200000
}
```

### 2.2 更新用戶信息

**接口地址**: `PUT /user/info`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**請求參數**:
```json
{
  "email": "newemail@example.com",
  "phone": "13800138001"
}
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null,
  "timestamp": 1640995200000
}
```

### 2.3 修改密碼

**接口地址**: `PUT /user/password`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**請求參數**:
```json
{
  "oldPassword": "123456",
  "newPassword": "654321"
}
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null,
  "timestamp": 1640995200000
}
```

## 3. 商品服務 (Product Service)

### 3.1 獲取商品列表

**接口地址**: `GET /product/list`

**請求參數**:
```
page: 1
size: 10
categoryId: 1
keyword: 手機
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "name": "iPhone 15",
        "description": "蘋果最新手機",
        "price": 5999.00,
        "stock": 100,
        "categoryId": 1,
        "status": 1,
        "createTime": "2024-01-01 00:00:00",
        "updateTime": "2024-01-01 00:00:00"
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  },
  "timestamp": 1640995200000
}
```

### 3.2 獲取商品詳情

**接口地址**: `GET /product/{id}`

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "name": "iPhone 15",
    "description": "蘋果最新手機",
    "price": 5999.00,
    "stock": 100,
    "categoryId": 1,
    "status": 1,
    "createTime": "2024-01-01 00:00:00",
    "updateTime": "2024-01-01 00:00:00"
  },
  "timestamp": 1640995200000
}
```

### 3.3 創建商品

**接口地址**: `POST /product`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**請求參數**:
```json
{
  "name": "iPhone 15",
  "description": "蘋果最新手機",
  "price": 5999.00,
  "stock": 100,
  "categoryId": 1
}
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1
  },
  "timestamp": 1640995200000
}
```

### 3.4 更新商品

**接口地址**: `PUT /product/{id}`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**請求參數**:
```json
{
  "name": "iPhone 15 Pro",
  "description": "蘋果最新手機",
  "price": 6999.00,
  "stock": 50,
  "categoryId": 1
}
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null,
  "timestamp": 1640995200000
}
```

### 3.5 刪除商品

**接口地址**: `DELETE /product/{id}`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null,
  "timestamp": 1640995200000
}
```

## 4. 訂單服務 (Order Service)

### 4.1 創建訂單

**接口地址**: `POST /order`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**請求參數**:
```json
{
  "items": [
    {
      "productId": 1,
      "quantity": 2
    }
  ],
  "address": "北京市朝陽區xxx街道xxx號",
  "phone": "13800138000",
  "remark": "請盡快發貨"
}
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "orderId": 1,
    "orderNo": "ORD202401010001",
    "totalAmount": 11998.00,
    "status": 0
  },
  "timestamp": 1640995200000
}
```

### 4.2 獲取訂單列表

**接口地址**: `GET /order/list`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**請求參數**:
```
page: 1
size: 10
status: 1
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "orderNo": "ORD202401010001",
        "userId": 1,
        "totalAmount": 11998.00,
        "status": 1,
        "createTime": "2024-01-01 00:00:00",
        "updateTime": "2024-01-01 00:00:00"
      }
    ],
    "total": 50,
    "size": 10,
    "current": 1,
    "pages": 5
  },
  "timestamp": 1640995200000
}
```

### 4.3 獲取訂單詳情

**接口地址**: `GET /order/{id}`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "orderNo": "ORD202401010001",
    "userId": 1,
    "totalAmount": 11998.00,
    "status": 1,
    "createTime": "2024-01-01 00:00:00",
    "updateTime": "2024-01-01 00:00:00",
    "items": [
      {
        "id": 1,
        "orderId": 1,
        "productId": 1,
        "productName": "iPhone 15",
        "productPrice": 5999.00,
        "quantity": 2,
        "totalAmount": 11998.00,
        "createTime": "2024-01-01 00:00:00"
      }
    ]
  },
  "timestamp": 1640995200000
}
```

### 4.4 取消訂單

**接口地址**: `PUT /order/{id}/cancel`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null,
  "timestamp": 1640995200000
}
```

## 5. 支付服務 (Payment Service)

### 5.1 創建支付

**接口地址**: `POST /payment`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**請求參數**:
```json
{
  "orderId": 1,
  "paymentMethod": "ALIPAY",
  "amount": 11998.00
}
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "paymentId": 1,
    "paymentNo": "PAY202401010001",
    "orderId": 1,
    "amount": 11998.00,
    "paymentMethod": "ALIPAY",
    "status": 0,
    "payUrl": "https://openapi.alipay.com/gateway.do?..."
  },
  "timestamp": 1640995200000
}
```

### 5.2 查詢支付狀態

**接口地址**: `GET /payment/{id}`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "paymentNo": "PAY202401010001",
    "orderId": 1,
    "userId": 1,
    "amount": 11998.00,
    "paymentMethod": "ALIPAY",
    "status": 1,
    "createTime": "2024-01-01 00:00:00",
    "updateTime": "2024-01-01 00:00:00"
  },
  "timestamp": 1640995200000
}
```

### 5.3 支付回調

**接口地址**: `POST /payment/callback`

**請求參數**:
```json
{
  "paymentNo": "PAY202401010001",
  "status": "SUCCESS",
  "sign": "abc123..."
}
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null,
  "timestamp": 1640995200000
}
```

## 6. 文件存儲服務 (Storage Service)

### 6.1 上傳文件

**接口地址**: `POST /storage/upload`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: multipart/form-data
```

**請求參數**:
```
file: [文件]
bucket: cursor-cloud
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "fileName": "image.jpg",
    "filePath": "/2024/01/01/image.jpg",
    "fileSize": 1024000,
    "fileType": "image/jpeg",
    "bucketName": "cursor-cloud",
    "objectName": "2024/01/01/image.jpg",
    "url": "http://localhost:9001/cursor-cloud/2024/01/01/image.jpg"
  },
  "timestamp": 1640995200000
}
```

### 6.2 下載文件

**接口地址**: `GET /storage/download/{id}`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**響應**: 文件流

### 6.3 刪除文件

**接口地址**: `DELETE /storage/{id}`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null,
  "timestamp": 1640995200000
}
```

### 6.4 獲取文件列表

**接口地址**: `GET /storage/list`

**請求頭**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**請求參數**:
```
page: 1
size: 10
fileType: image
```

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "fileName": "image.jpg",
        "filePath": "/2024/01/01/image.jpg",
        "fileSize": 1024000,
        "fileType": "image/jpeg",
        "bucketName": "cursor-cloud",
        "objectName": "2024/01/01/image.jpg",
        "url": "http://localhost:9001/cursor-cloud/2024/01/01/image.jpg",
        "userId": 1,
        "createTime": "2024-01-01 00:00:00"
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  },
  "timestamp": 1640995200000
}
```

## 7. 監控服務 (Monitor Service)

### 7.1 獲取服務健康狀態

**接口地址**: `GET /monitor/health`

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "status": "UP",
    "services": {
      "cursor-cloud-gateway": "UP",
      "cursor-cloud-auth": "UP",
      "cursor-cloud-user": "UP",
      "cursor-cloud-product": "UP",
      "cursor-cloud-order": "UP",
      "cursor-cloud-payment": "UP",
      "cursor-cloud-storage": "UP"
    }
  },
  "timestamp": 1640995200000
}
```

### 7.2 獲取系統指標

**接口地址**: `GET /monitor/metrics`

**響應示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "cpu": {
      "usage": 45.2,
      "cores": 8
    },
    "memory": {
      "total": 16384,
      "used": 8192,
      "free": 8192,
      "usage": 50.0
    },
    "disk": {
      "total": 1000000,
      "used": 500000,
      "free": 500000,
      "usage": 50.0
    },
    "network": {
      "bytesReceived": 1024000,
      "bytesSent": 512000
    }
  },
  "timestamp": 1640995200000
}
```

## 錯誤碼說明

| 錯誤碼 | 說明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 請求參數錯誤 |
| 401 | 未授權 |
| 403 | 禁止訪問 |
| 404 | 資源不存在 |
| 429 | 請求過於頻繁 |
| 500 | 服務器內部錯誤 |
| 1000 | 用戶不存在 |
| 1001 | 用戶名或密碼錯誤 |
| 1002 | 用戶已存在 |
| 2000 | 商品不存在 |
| 2001 | 商品庫存不足 |
| 3000 | 訂單不存在 |
| 3001 | 訂單狀態錯誤 |
| 4000 | 支付失敗 |
| 5000 | 文件上傳失敗 |

## 認證說明

### JWT Token格式

```
Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTY0MDk5NTIwMCwiZXhwIjoxNjQxMDA4ODAwfQ.xxx
```

### Token過期處理

當訪問令牌過期時，可以使用刷新令牌獲取新的訪問令牌：

1. 調用刷新接口：`POST /auth/refresh`
2. 使用新的訪問令牌繼續訪問其他接口

## 限流說明

為了保護系統穩定運行，對以下接口進行了限流：

- 登錄接口：10次/分鐘
- 註冊接口：5次/分鐘
- 文件上傳：25次/分鐘
- 支付接口：10次/分鐘

當請求超過限制時，會返回429錯誤碼。

## 分佈式事務說明

在創建訂單時，涉及以下分佈式事務：

1. 創建訂單記錄
2. 扣減商品庫存
3. 創建支付記錄

使用Seata確保事務的一致性，如果任何步驟失敗，會自動回滾所有操作。

## 文件上傳說明

### 支持的文件類型

- 圖片：jpg, jpeg, png, gif, webp
- 文檔：pdf, doc, docx, xls, xlsx, ppt, pptx
- 視頻：mp4, avi, mov, wmv
- 音頻：mp3, wav, aac

### 文件大小限制

- 圖片：最大10MB
- 文檔：最大50MB
- 視頻：最大500MB
- 音頻：最大100MB

### 存儲策略

文件按照日期分目錄存儲，格式為：`/年/月/日/文件名`

## 開發環境

### 本地開發

1. 啟動Nacos服務
2. 啟動Redis服務
3. 啟動MySQL服務
4. 啟動MinIO服務
5. 啟動各個微服務

### 測試數據

可以使用以下測試賬號：

- 用戶名：admin
- 密碼：123456

### 接口測試

推薦使用Postman或Swagger UI進行接口測試：

- Swagger UI：http://localhost:8080/swagger-ui.html
- Knife4j：http://localhost:8080/doc.html 
package com.cursorcloud.product.controller;

import com.cursorcloud.product.entity.Product;
import com.cursorcloud.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品控制器
 *
 * @author cursorcloud
 */
@Tag(name = "商品管理", description = "商品相關接口")
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "獲取商品詳情")
    @GetMapping("/{productId}")
    public Map<String, Object> getProduct(@PathVariable Long productId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Product product = productService.getById(productId);
            if (product != null) {
                result.put("success", true);
                result.put("data", product);
            } else {
                result.put("success", false);
                result.put("message", "商品不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "根據分類查詢商品")
    @GetMapping("/category/{categoryId}")
    public Map<String, Object> getProductsByCategory(@PathVariable Long categoryId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Product> products = productService.findByCategoryId(categoryId);
            result.put("success", true);
            result.put("data", products);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "搜索商品")
    @GetMapping("/search")
    public Map<String, Object> searchProducts(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Product> products = productService.searchByKeyword(keyword);
            result.put("success", true);
            result.put("data", products);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取熱門商品")
    @GetMapping("/hot")
    public Map<String, Object> getHotProducts(@RequestParam(defaultValue = "10") int limit) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Product> products = productService.getHotProducts(limit);
            result.put("success", true);
            result.put("data", products);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "獲取推薦商品")
    @GetMapping("/recommended")
    public Map<String, Object> getRecommendedProducts(@RequestParam(defaultValue = "10") int limit) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Product> products = productService.getRecommendedProducts(limit);
            result.put("success", true);
            result.put("data", products);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "檢查商品庫存")
    @GetMapping("/{productId}/stock")
    public Map<String, Object> checkStock(@PathVariable Long productId, @RequestParam Integer quantity) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean available = productService.checkStock(productId, quantity);
            result.put("success", true);
            result.put("available", available);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "更新商品庫存")
    @PostMapping("/{productId}/stock")
    public Map<String, Object> updateStock(@PathVariable Long productId, @RequestParam Integer quantity) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = productService.updateStock(productId, quantity);
            result.put("success", success);
            result.put("message", success ? "庫存更新成功" : "庫存更新失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "增加商品銷量")
    @PostMapping("/{productId}/sales")
    public Map<String, Object> increaseSales(@PathVariable Long productId, @RequestParam Integer quantity) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = productService.increaseSales(productId, quantity);
            result.put("success", success);
            result.put("message", success ? "銷量更新成功" : "銷量更新失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "創建商品")
    @PostMapping
    public Map<String, Object> createProduct(@RequestBody Product product) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = productService.save(product);
            result.put("success", success);
            result.put("message", success ? "商品創建成功" : "商品創建失敗");
            if (success) {
                result.put("productId", product.getId());
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "更新商品")
    @PutMapping("/{productId}")
    public Map<String, Object> updateProduct(@PathVariable Long productId, @RequestBody Product product) {
        Map<String, Object> result = new HashMap<>();
        try {
            product.setId(productId);
            boolean success = productService.updateById(product);
            result.put("success", success);
            result.put("message", success ? "商品更新成功" : "商品更新失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @Operation(summary = "刪除商品")
    @DeleteMapping("/{productId}")
    public Map<String, Object> deleteProduct(@PathVariable Long productId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = productService.removeById(productId);
            result.put("success", success);
            result.put("message", success ? "商品刪除成功" : "商品刪除失敗");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
} 
package com.cursorcloud.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cursorcloud.product.entity.Product;
import com.cursorcloud.product.mapper.ProductMapper;
import com.cursorcloud.product.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品服務實現類
 *
 * @author cursorcloud
 */
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public List<Product> findByCategoryId(Long categoryId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getCategoryId, categoryId)
                .eq(Product::getStatus, 1)
                .orderByDesc(Product::getCreateTime);
        return list(wrapper);
    }

    @Override
    public List<Product> searchByKeyword(String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Product::getName, keyword)
                .or()
                .like(Product::getDescription, keyword)
                .or()
                .like(Product::getBrand, keyword)
                .eq(Product::getStatus, 1)
                .orderByDesc(Product::getSales);
        return list(wrapper);
    }

    @Override
    public List<Product> getHotProducts(int limit) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1)
                .orderByDesc(Product::getSales)
                .last("LIMIT " + limit);
        return list(wrapper);
    }

    @Override
    public List<Product> getRecommendedProducts(int limit) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1)
                .orderByDesc(Product::getRating)
                .last("LIMIT " + limit);
        return list(wrapper);
    }

    @Override
    @Transactional
    public boolean updateStock(Long productId, Integer quantity) {
        LambdaUpdateWrapper<Product> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Product::getId, productId)
                .setSql("stock = stock - " + quantity)
                .ge(Product::getStock, quantity);
        return update(wrapper);
    }

    @Override
    public boolean checkStock(Long productId, Integer quantity) {
        Product product = getById(productId);
        return product != null && product.getStock() >= quantity;
    }

    @Override
    @Transactional
    public boolean increaseSales(Long productId, Integer quantity) {
        LambdaUpdateWrapper<Product> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Product::getId, productId)
                .setSql("sales = sales + " + quantity);
        return update(wrapper);
    }
} 
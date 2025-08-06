package com.multilevelcache;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 多級緩存應用程序主類
 * 
 * @author MultiLevelCache Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableCaching
public class MultiLevelCacheApplication {

    public static void main(String[] args) {
        SpringApplication.run(MultiLevelCacheApplication.class, args);
    }
} 
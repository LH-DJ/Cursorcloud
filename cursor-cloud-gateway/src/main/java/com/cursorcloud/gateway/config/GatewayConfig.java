package com.cursorcloud.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

/**
 * 網關配置類
 *
 * @author cursorcloud
 */
@Configuration
public class GatewayConfig {

    /**
     * 跨域配置
     */
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("*");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsWebFilter(source);
    }

    /**
     * 自定義路由配置
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // 健康檢查路由
                .route("health_check", r -> r.path("/health/**")
                        .filters(f -> f.rewritePath("/health/(?<segment>.*)", "/${segment}"))
                        .uri("http://localhost:8080"))
                // API文檔路由
                .route("api_docs", r -> r.path("/docs/**")
                        .filters(f -> f.rewritePath("/docs/(?<segment>.*)", "/${segment}"))
                        .uri("http://localhost:8080"))
                .build();
    }
} 
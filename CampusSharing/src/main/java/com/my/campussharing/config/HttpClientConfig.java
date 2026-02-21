package com.my.campussharing.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * HTTP客户端配置类
 * @author 20225080902007
 * @description HTTP客户端配置类，用于配置RestTemplate等HTTP客户端
 * @createDate 2025-11-14
 */
@Configuration
public class HttpClientConfig {

    /**
     * 配置RestTemplate Bean
     * @return RestTemplate实例
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
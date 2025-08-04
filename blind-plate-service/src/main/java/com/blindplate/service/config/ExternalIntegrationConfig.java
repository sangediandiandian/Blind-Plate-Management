package com.blindplate.service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.web.client.RestTemplate;

/**
 * 外部系统集成配置
 */
@Configuration
@EnableRetry
public class ExternalIntegrationConfig {
    
    @Value("${external.workpermit.api.timeout:30000}")
    private int apiTimeout;
    
    @Value("${external.workpermit.api.connectionTimeout:10000}")
    private int connectionTimeout;
    
    /**
     * 配置RestTemplate用于外部系统调用
     */
    @Bean
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setRequestFactory(clientHttpRequestFactory());
        return restTemplate;
    }
    
    /**
     * 配置HTTP请求工厂
     */
    @Bean
    public ClientHttpRequestFactory clientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setReadTimeout(apiTimeout);
        factory.setConnectTimeout(connectionTimeout);
        return factory;
    }
}
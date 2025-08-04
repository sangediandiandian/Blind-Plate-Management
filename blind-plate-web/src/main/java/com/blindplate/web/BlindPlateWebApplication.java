package com.blindplate.web;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 盲板管理系统Web端启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.blindplate"})
@MapperScan("com.blindplate.service.mapper")
public class BlindPlateWebApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(BlindPlateWebApplication.class, args);
    }
}
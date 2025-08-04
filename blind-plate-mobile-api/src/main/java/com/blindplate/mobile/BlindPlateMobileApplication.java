package com.blindplate.mobile;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 盲板管理系统移动端API启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.blindplate"})
@MapperScan("com.blindplate.service.mapper")
public class BlindPlateMobileApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(BlindPlateMobileApplication.class, args);
    }
}
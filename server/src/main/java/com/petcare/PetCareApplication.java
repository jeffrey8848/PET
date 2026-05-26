package com.petcare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 宠伴行平台Spring Boot启动类
 */
@SpringBootApplication
public class PetCareApplication {

    /**
     * 应用入口方法
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(PetCareApplication.class, args);
    }
}

package com.lightledger;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * 主应用类
 * 
 * 排除自动配置说明：
 * - UserDetailsServiceAutoConfiguration：禁用 Spring Security 默认的 UserDetailsService 自动配置
 *   这样可以避免 Spring Security 自动生成默认用户和密码（"Using generated security password"）
 *   我们使用自定义的 AuthService 和数据库中的用户进行认证
 */
@SpringBootApplication(exclude = {UserDetailsServiceAutoConfiguration.class})
@MapperScan("com.lightledger.mapper")
public class FinSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(FinSystemApplication.class, args);
    }
}




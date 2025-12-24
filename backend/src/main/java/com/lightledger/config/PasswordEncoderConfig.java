package com.lightledger.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码编码器配置
 * 
 * 说明：
 * - 使用 BCryptPasswordEncoder 作为密码加密器
 * - 这个 Bean 会被 AuthService 注入使用
 * - 确保整个应用使用同一个 PasswordEncoder 实例
 */
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}




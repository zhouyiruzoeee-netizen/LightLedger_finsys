package com.lightledger.util;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码哈希验证测试
 * 
 * 用途：验证 seed.sql 中的密码 hash 是否正确
 */
public class PasswordHashGeneratorTest {
    
    @Test
    public void verifySeedPasswordHash() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // seed.sql 中的 hash
        String hashFromSeed = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5C";
        // seed.sql 注释中说的密码是 "123456"
        String expectedPassword = "123456";
        
        System.out.println("=== 验证 seed.sql 中的密码 hash ===");
        System.out.println("Hash from seed.sql: " + hashFromSeed);
        System.out.println("Expected password: " + expectedPassword);
        
        boolean matches = encoder.matches(expectedPassword, hashFromSeed);
        System.out.println("匹配结果: " + matches);
        
        if (!matches) {
            System.out.println("\n❌ 警告：seed.sql 中的 hash 不匹配密码 '123456'！");
            System.out.println("需要生成新的 hash 并更新 seed.sql");
            
            // 生成正确的 hash
            String correctHash = encoder.encode(expectedPassword);
            System.out.println("\n=== 生成正确的 hash ===");
            System.out.println("新 hash: " + correctHash);
            System.out.println("\n请使用以下 SQL 更新数据库：");
            System.out.println("UPDATE users SET password = '" + correctHash + "' WHERE username = 'admin';");
        } else {
            System.out.println("\n✅ seed.sql 中的 hash 是正确的！");
        }
    }
    
    @Test
    public void generateNewPasswordHash() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "123456";
        
        System.out.println("=== 生成新的密码 hash ===");
        System.out.println("密码: " + password);
        
        // 生成多个 hash（BCrypt 每次生成都不同，但都能匹配）
        for (int i = 1; i <= 3; i++) {
            String hash = encoder.encode(password);
            System.out.println("Hash " + i + ": " + hash);
            
            // 验证生成的 hash 是否匹配
            boolean matches = encoder.matches(password, hash);
            System.out.println("  验证结果: " + matches);
        }
    }
}



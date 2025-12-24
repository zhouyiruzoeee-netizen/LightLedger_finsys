package com.lightledger.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码哈希生成工具
 * 
 * 用途：
 * - 生成BCrypt密码哈希值用于数据库初始化
 * - 验证现有哈希值是否匹配指定密码
 * 
 * 使用方法：
 * 1. 生成新哈希：修改main方法中的password变量，运行后复制输出的hash到数据库
 * 2. 验证哈希：修改main方法中的password和hashToVerify变量，运行后查看匹配结果
 * 
 * 注意：
 * - BCrypt每次生成的hash都不同（因为包含随机salt），但同一个密码的hash都可以通过matches验证
 * - 数据库中的password字段必须是VARCHAR(255)或更长，以存储完整的BCrypt hash（60字符）
 */
public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // ========== 验证 seed.sql 中的哈希 ==========
        System.out.println("========================================");
        System.out.println("验证 seed.sql 中的密码哈希");
        System.out.println("========================================");
        
        // 从seed.sql中复制的admin用户密码哈希
        String hashFromSeed = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5C";
        String expectedPassword = "123456";  // seed.sql 注释中说的密码
        
        System.out.println("Hash from seed.sql: " + hashFromSeed);
        System.out.println("Expected password: " + expectedPassword);
        System.out.println();
        
        boolean matches = encoder.matches(expectedPassword, hashFromSeed);
        System.out.println("匹配结果: " + matches);
        
        if (!matches) {
            System.out.println();
            System.out.println("❌ 警告：seed.sql 中的 hash 不匹配密码 '123456'！");
            System.out.println("这是导致登录失败的根本原因！");
            System.out.println();
            System.out.println("========================================");
            System.out.println("生成正确的密码哈希");
            System.out.println("========================================");
            
            // 生成正确的 hash（生成3个，都可以使用）
            System.out.println("为密码 '123456' 生成新的 BCrypt hash：");
            System.out.println();
            for (int i = 1; i <= 3; i++) {
                String correctHash = encoder.encode(expectedPassword);
                boolean verifyNewHash = encoder.matches(expectedPassword, correctHash);
                System.out.println("Hash " + i + ": " + correctHash);
                System.out.println("  验证: " + verifyNewHash);
                System.out.println();
            }
            
            System.out.println("========================================");
            System.out.println("修复步骤：");
            System.out.println("========================================");
            System.out.println("1. 复制上面任意一个 hash");
            System.out.println("2. 更新数据库：");
            System.out.println("   UPDATE users SET password = '复制的hash' WHERE username = 'admin';");
            System.out.println("3. 或者更新 seed.sql 文件，然后重新导入数据");
            System.out.println();
        } else {
            System.out.println();
            System.out.println("✅ seed.sql 中的 hash 是正确的！");
            System.out.println("如果仍然无法登录，请检查：");
            System.out.println("1. 数据库中的实际数据是否与 seed.sql 一致");
            System.out.println("2. 查看后端日志中的详细错误信息");
            System.out.println("3. 确认用户状态为 'active'");
        }
        
        System.out.println();
        System.out.println("========================================");
        System.out.println("生成新密码哈希（如果需要）");
        System.out.println("========================================");
        String password = "123456";  // 要加密的密码
        String hash = encoder.encode(password);
        System.out.println("密码: " + password);
        System.out.println("哈希: " + hash);
        System.out.println("验证: " + encoder.matches(password, hash));
    }
}

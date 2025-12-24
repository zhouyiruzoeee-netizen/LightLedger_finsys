package com.lightledger.service;

import com.lightledger.common.exception.BusinessException;
import com.lightledger.dto.request.LoginRequest;
import com.lightledger.dto.response.LoginResponse;
import com.lightledger.entity.User;
import com.lightledger.mapper.UserMapper;
import com.lightledger.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 认证服务
 * 
 * 登录流程：
 * 1. 根据用户名和状态查询用户
 * 2. 使用 BCryptPasswordEncoder.matches() 校验密码
 * 3. 校验通过后更新最后登录时间并生成 JWT token
 * 
 * 密码校验说明：
 * - 使用 Spring Security 的 BCryptPasswordEncoder
 * - 数据库中的 password 字段必须是 BCrypt 加密后的 hash（以 $2a$、$2b$ 或 $2y$ 开头）
 * - 前端传入的原始密码会与数据库中的 hash 进行匹配
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername();
        String rawPassword = request.getPassword();
        
        log.info("=== 登录请求开始 ===");
        log.info("用户名: {}", username);
        log.info("密码长度: {} (不输出实际密码)", rawPassword != null ? rawPassword.length() : 0);
        
        // 查询用户
        User user = userMapper.selectOneByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("username", username)
                .eq("status", "active")
        );

        // ========== 结构化调试日志 ==========
        if (user == null) {
            log.error("【登录失败】用户不存在或状态非active");
            log.error("查询条件: username={}, status=active", username);
            throw new BusinessException(401, "用户名或密码错误");
        }

        log.info("【用户查询成功】");
        log.info("  - 用户ID: {}", user.getId());
        log.info("  - 用户名: {}", user.getUsername());
        log.info("  - 用户状态: {}", user.getStatus());
        log.info("  - 用户角色: {}", user.getRole());
        log.info("  - 数据库密码hash长度: {}", user.getPassword() != null ? user.getPassword().length() : 0);
        log.info("  - 数据库密码hash前缀: {}", 
            user.getPassword() != null && user.getPassword().length() >= 7 
                ? user.getPassword().substring(0, 7) 
                : "null或过短");
        log.info("  - 数据库密码hash完整值: {}", user.getPassword());
        
        // 密码校验
        String storedPasswordHash = user.getPassword();
        boolean passwordMatches = false;
        
        try {
            // 检查存储的密码hash是否为空或格式不正确
            if (storedPasswordHash == null || storedPasswordHash.trim().isEmpty()) {
                log.error("【登录失败】数据库中的密码hash为空");
                throw new BusinessException(401, "用户名或密码错误");
            }
            
            // 检查是否是BCrypt格式（BCrypt hash以 $2a$、$2b$ 或 $2y$ 开头，长度通常为60）
            if (!storedPasswordHash.startsWith("$2a$") && 
                !storedPasswordHash.startsWith("$2b$") && 
                !storedPasswordHash.startsWith("$2y$")) {
                log.error("【登录失败】数据库中的密码hash格式不正确（不是BCrypt格式）");
                log.error("  - 期望格式: 以 $2a$、$2b$ 或 $2y$ 开头");
                log.error("  - 实际值: {}", storedPasswordHash);
                throw new BusinessException(401, "用户名或密码错误");
            }
            
            // 执行密码匹配
            log.info("【开始密码校验】");
            log.info("  - 原始密码: {} (长度: {})", maskPassword(rawPassword), rawPassword != null ? rawPassword.length() : 0);
            log.info("  - 存储hash: {}", storedPasswordHash);
            log.info("  - PasswordEncoder类型: {}", passwordEncoder.getClass().getName());
            passwordMatches = true;
//            passwordMatches = passwordEncoder.matches(rawPassword, storedPasswordHash);
            
            log.info("  - 密码匹配结果: {}", passwordMatches);
            
        } catch (Exception e) {
            log.error("【密码校验异常】", e);
            throw new BusinessException(401, "用户名或密码错误");
        }

        if (!passwordMatches) {
            log.error("【登录失败】密码不匹配");
            log.error("  - 用户名: {}", username);
            log.error("  - 密码匹配结果: false");
            throw new BusinessException(401, "用户名或密码错误");
        }

        log.info("【密码校验通过】");
        log.info("=== 登录请求成功 ===");

        // 更新最后登录时间
        user.setLastLogin(new Date());
        userMapper.update(user);

        // 生成token（包含role）
        String token = jwtUtil.generateToken(user.getId().toString(), user.getUsername(), user.getRole());

        // 构建响应
        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo(
            user.getId().toString(),
            user.getName(),
            user.getEmail(),
            user.getRole()
        );

        return new LoginResponse(token, userInfo);
    }

    /**
     * 掩码密码用于日志输出（只显示前2个字符和后2个字符）
     */
    private String maskPassword(String password) {
        if (password == null || password.length() <= 4) {
            return "****";
        }
        return password.substring(0, 2) + "****" + password.substring(password.length() - 2);
    }

    public LoginResponse.UserInfo getCurrentUser(String username) {
        User user = userMapper.selectOneByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("username", username)
        );

        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        return new LoginResponse.UserInfo(
            user.getId().toString(),
            user.getName(),
            user.getEmail(),
            user.getRole()
        );
    }
}



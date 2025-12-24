package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.dto.request.LoginRequest;
import com.lightledger.dto.response.LoginResponse;
import com.lightledger.security.JwtUtil;
import com.lightledger.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 
 * 说明：
 * - /auth/login 接口走自定义的 AuthService.login() 方法
 * - 不使用 Spring Security 的默认表单登录
 * - 登录失败由 BusinessException 控制，返回 401 错误
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    /**
     * 用户登录接口
     * 
     * 流程：
     * 1. 接收用户名和密码
     * 2. 调用 AuthService.login() 进行认证
     * 3. 认证成功返回 JWT token 和用户信息
     * 4. 认证失败抛出 BusinessException（由 GlobalExceptionHandler 处理）
     */
    @PostMapping("/login")
    public ApiResult<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ApiResult.success(response);
    }

    @GetMapping("/me")
    public ApiResult<LoginResponse.UserInfo> getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        LoginResponse.UserInfo userInfo = authService.getCurrentUser(username);
        return ApiResult.success(userInfo);
    }
}




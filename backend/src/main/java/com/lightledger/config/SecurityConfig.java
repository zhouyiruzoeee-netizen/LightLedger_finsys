package com.lightledger.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lightledger.common.ApiResult;
import com.lightledger.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;

    /**
     * SecurityFilterChain 配置
     * 
     * 关键配置说明：
     * 1. 禁用 formLogin 和 httpBasic：不使用 Spring Security 默认的表单登录和 HTTP Basic 认证
     * 2. 使用 STATELESS 会话：基于 JWT 的无状态认证
     * 3. /auth/login 设置为 permitAll()：允许匿名访问登录接口，走自定义的 AuthController
     * 4. 其他接口默认 require authentication：需要 JWT token 认证
     * 5. 自定义 JWT 过滤器：在 UsernamePasswordAuthenticationFilter 之前执行
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF（因为使用 JWT 无状态认证）
            .csrf(csrf -> csrf.disable())
            // 禁用默认的表单登录（使用自定义的 /auth/login 接口）
            .formLogin(formLogin -> formLogin.disable())
            // 禁用 HTTP Basic 认证
            .httpBasic(httpBasic -> httpBasic.disable())
            // 使用无状态会话（基于 JWT）
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // 公开接口：登录和注册不需要认证
                .requestMatchers("/auth/login", "/auth/register").permitAll()
                // Swagger 文档接口允许匿名访问
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                // 角色权限控制
                // 应付模块：ACCOUNTANT, MANAGER, PURCHASE
                .requestMatchers("/ap/**").hasAnyRole("ACCOUNTANT", "MANAGER", "PURCHASE")
                // 应收模块：ACCOUNTANT, MANAGER, SALES
                .requestMatchers("/ar/**").hasAnyRole("ACCOUNTANT", "MANAGER", "SALES")
                // 总账模块：ACCOUNTANT, MANAGER
                .requestMatchers("/gl/**").hasAnyRole("ACCOUNTANT", "MANAGER")
                // 费用模块：ACCOUNTANT, MANAGER
                .requestMatchers("/expense/**").hasAnyRole("ACCOUNTANT", "MANAGER")
                // 报表模块：所有角色（只读权限在业务层控制）
                .requestMatchers("/reports/**").authenticated()
                // 设置模块：ACCOUNTANT, MANAGER
                .requestMatchers("/settings/**").hasAnyRole("ACCOUNTANT", "MANAGER")
                // 仪表盘：所有角色
                .requestMatchers("/dashboard/**").authenticated()
                // 其他所有接口都需要认证
                .anyRequest().authenticated()
            )
            .exceptionHandling(exceptions -> exceptions
                // 未认证时返回401 JSON
                .authenticationEntryPoint(authenticationEntryPoint())
                // 已认证但无权限时返回403 JSON
                .accessDeniedHandler(accessDeniedHandler())
            )
            // 在 UsernamePasswordAuthenticationFilter 之前添加自定义 JWT 过滤器
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            
            ApiResult<?> result = ApiResult.error(401, "未认证或认证已过期: " + authException.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(result));
        };
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) -> {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            
            ApiResult<?> result = ApiResult.error(403, "没有权限访问: " + accessDeniedException.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(result));
        };
    }
}


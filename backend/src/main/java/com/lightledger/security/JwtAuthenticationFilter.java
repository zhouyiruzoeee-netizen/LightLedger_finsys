package com.lightledger.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String path = request.getRequestURI();
        
        // 放行登录接口和Swagger文档
        if (path.startsWith("/auth/login") || 
            path.startsWith("/swagger") || 
            path.startsWith("/v3/api-docs")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = getTokenFromRequest(request);
        
        // 确保 SecurityContext 是干净的（清除可能存在的旧认证信息）
        SecurityContextHolder.clearContext();
        
        if (StringUtils.hasText(token)) {
            try {
                // 检查 token 是否过期
                if (jwtUtil.isTokenExpired(token)) {
                    logger.debug("JWT Filter: Token expired for path: " + path);
                    // Token过期，SecurityContext已清空，继续过滤链让Security返回401
                    filterChain.doFilter(request, response);
                    return;
                }
                
                String username = jwtUtil.getUsernameFromToken(token);
                String userId = jwtUtil.getUserIdFromToken(token);
                String role = jwtUtil.getRoleFromToken(token);
                
                logger.debug("JWT Filter: Authenticated user: " + username + " (userId: " + userId + ", role: " + role + ") for path: " + path);
                
                // 创建权限列表
                java.util.List<org.springframework.security.core.GrantedAuthority> authorities = new ArrayList<>();
                if (role != null) {
                    authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + role));
                }
                
                UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(
                        username, 
                        null, 
                        authorities
                    );
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                logger.debug("JWT Filter: Authentication set in SecurityContext for user: " + username);
            } catch (Exception e) {
                logger.debug("JWT Filter: Token parsing failed for path: " + path + ", error: " + e.getMessage());
                // Token解析失败，SecurityContext已清空，继续过滤链让Security返回401
            }
        } else {
            logger.debug("JWT Filter: No token found for path: " + path);
        }
        
        filterChain.doFilter(request, response);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        // 优先从 Authorization header 读取
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        
        // 如果 header 没有，尝试从 Cookie 读取 Admin-Token
        jakarta.servlet.http.Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (jakarta.servlet.http.Cookie cookie : cookies) {
                if ("Admin-Token".equals(cookie.getName())) {
                    String token = cookie.getValue();
                    if (StringUtils.hasText(token)) {
                        return token;
                    }
                }
            }
        }
        
        return null;
    }
}


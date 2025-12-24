package com.lightledger.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class RoleBasedAccessControl {
    
    /**
     * 检查当前用户是否有权限访问指定模块
     * @param module 模块名称：ap, ar, gl, expense, reports, settings, dashboard
     * @return true if allowed
     */
    public static boolean canAccessModule(String module) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }
        
        String role = getCurrentUserRole();
        if (role == null) {
            return false;
        }
        
        // ACCOUNTANT 和 MANAGER 可以访问所有模块
        if (Role.ACCOUNTANT.equals(role) || Role.MANAGER.equals(role)) {
            return true;
        }
        
        // SALES 只能访问应收模块、仪表盘（只读）、报表（只读）
        if (Role.SALES.equals(role)) {
            return "ar".equals(module) || "dashboard".equals(module) || "reports".equals(module);
        }
        
        // PURCHASE 只能访问应付模块、仪表盘（只读）、报表（只读）
        if (Role.PURCHASE.equals(role)) {
            return "ap".equals(module) || "dashboard".equals(module) || "reports".equals(module);
        }
        
        return false;
    }
    
    /**
     * 检查当前用户是否有权限执行写操作（非只读）
     */
    public static boolean canWrite(String module) {
        String role = getCurrentUserRole();
        if (role == null) {
            return false;
        }
        
        // ACCOUNTANT 和 MANAGER 可以写
        if (Role.ACCOUNTANT.equals(role) || Role.MANAGER.equals(role)) {
            return true;
        }
        
        // SALES 只能写应收模块
        if (Role.SALES.equals(role)) {
            return "ar".equals(module);
        }
        
        // PURCHASE 只能写应付模块
        if (Role.PURCHASE.equals(role)) {
            return "ap".equals(module);
        }
        
        return false;
    }
    
    public static String getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return null;
        }
        
        // 从 Authentication 的 details 或 principal 中获取 role
        // 这里需要从 JWT token 中解析 role
        Object principal = auth.getPrincipal();
        if (principal instanceof String) {
            // 如果 principal 是 username，需要从其他地方获取 role
            // 实际应该从 JWT token 中解析
            return null;
        }
        
        Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
        for (GrantedAuthority authority : authorities) {
            String authorityStr = authority.getAuthority();
            if (authorityStr.startsWith("ROLE_")) {
                return authorityStr.substring(5);
            }
        }
        
        return null;
    }
}




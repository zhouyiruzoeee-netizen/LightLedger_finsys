package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.entity.CompanyInfo;
import com.lightledger.entity.User;
import com.lightledger.service.SettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final SettingsService settingsService;

    @GetMapping("/company")
    public ApiResult<CompanyInfo> getCompanyInfo() {
        CompanyInfo info = settingsService.getCompanyInfo();
        return ApiResult.success(info);
    }

    @PutMapping("/company")
    public ApiResult<CompanyInfo> updateCompanyInfo(@RequestBody CompanyInfo companyInfo) {
        CompanyInfo updated = settingsService.updateCompanyInfo(companyInfo);
        return ApiResult.success(updated);
    }

    @GetMapping("/users")
    public ApiResult<List<User>> getUserList() {
        List<User> users = settingsService.getUserList();
        return ApiResult.success(users);
    }

    @PostMapping("/users")
    public ApiResult<User> createUser(@RequestBody User user, Authentication authentication) {
        String username = authentication.getName();
        User created = settingsService.createUser(user, username);
        return ApiResult.success(created);
    }

    @PutMapping("/users/{id}")
    public ApiResult<User> updateUser(
            @PathVariable Long id,
            @RequestBody User user,
            Authentication authentication) {
        String username = authentication.getName();
        User updated = settingsService.updateUser(id, user, username);
        return ApiResult.success(updated);
    }

    @DeleteMapping("/users/{id}")
    public ApiResult<Void> deleteUser(@PathVariable Long id) {
        settingsService.deleteUser(id);
        return ApiResult.success(null);
    }
}






package com.lightledger.service;

import com.lightledger.common.exception.BusinessException;
import com.lightledger.entity.CompanyInfo;
import com.lightledger.entity.User;
import com.lightledger.mapper.CompanyInfoMapper;
import com.lightledger.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SettingsService {

    private final CompanyInfoMapper companyInfoMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public CompanyInfo getCompanyInfo() {
        List<CompanyInfo> list = companyInfoMapper.selectAll();
        return list.isEmpty() ? null : list.get(0);
    }

    public CompanyInfo updateCompanyInfo(CompanyInfo companyInfo) {
        List<CompanyInfo> list = companyInfoMapper.selectAll();
        if (list.isEmpty()) {
            companyInfoMapper.insert(companyInfo);
        } else {
            companyInfo.setId(list.get(0).getId());
            companyInfoMapper.update(companyInfo);
        }
        return companyInfo;
    }

    public List<User> getUserList() {
        return userMapper.selectAll();
    }

    /**
     * 创建用户
     */
    @Transactional
    public User createUser(User user, String username) {
        // 检查用户名是否已存在
        User existing = userMapper.selectOneByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("username", user.getUsername())
        );
        if (existing != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        // 检查邮箱是否已存在
        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            User existingEmail = userMapper.selectOneByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                    .eq("email", user.getEmail())
            );
            if (existingEmail != null) {
                throw new BusinessException(400, "邮箱已存在");
            }
        }

        // 加密密码
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            // 默认密码
            user.setPassword(passwordEncoder.encode("123456"));
        }

        // 设置默认值
        if (user.getStatus() == null || user.getStatus().isEmpty()) {
            user.setStatus("active");
        }
        user.setCreatedAt(new Date());
        user.setCreatedBy(username);

        userMapper.insert(user);
        return user;
    }

    /**
     * 更新用户
     */
    @Transactional
    public User updateUser(Long id, User user, String username) {
        User existing = userMapper.selectOneById(id);
        if (existing == null) {
            throw new BusinessException(404, "用户不存在");
        }

        // 检查用户名是否被其他用户使用
        if (user.getUsername() != null && !user.getUsername().equals(existing.getUsername())) {
            User existingUsername = userMapper.selectOneByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                    .eq("username", user.getUsername())
                    .ne("id", id)
            );
            if (existingUsername != null) {
                throw new BusinessException(400, "用户名已存在");
            }
        }

        // 检查邮箱是否被其他用户使用
        if (user.getEmail() != null && !user.getEmail().isEmpty() && 
            !user.getEmail().equals(existing.getEmail())) {
            User existingEmail = userMapper.selectOneByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                    .eq("email", user.getEmail())
                    .ne("id", id)
            );
            if (existingEmail != null) {
                throw new BusinessException(400, "邮箱已存在");
            }
        }

        // 如果提供了新密码，则加密更新
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            // 不更新密码，保持原密码
            user.setPassword(null);
        }

        user.setId(id);
        user.setUpdatedAt(new Date());
        user.setUpdatedBy(username);

        // 如果密码为null，则不更新密码字段（保持原密码）
        if (user.getPassword() == null) {
            // 只更新非null字段
            User updateUser = new User();
            updateUser.setId(id);
            if (user.getUsername() != null) updateUser.setUsername(user.getUsername());
            if (user.getName() != null) updateUser.setName(user.getName());
            if (user.getEmail() != null) updateUser.setEmail(user.getEmail());
            if (user.getRole() != null) updateUser.setRole(user.getRole());
            if (user.getStatus() != null) updateUser.setStatus(user.getStatus());
            updateUser.setUpdatedAt(new Date());
            updateUser.setUpdatedBy(username);
            userMapper.update(updateUser);
        } else {
            userMapper.update(user);
        }

        return userMapper.selectOneById(id);
    }

    /**
     * 删除用户
     */
    @Transactional
    public void deleteUser(Long id) {
        User user = userMapper.selectOneById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        // 可以添加业务校验，比如检查是否有未完成的业务等
        // 这里简化处理，直接删除

        userMapper.deleteById(id);
    }
}






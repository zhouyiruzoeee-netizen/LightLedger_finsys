package com.lightledger.service;

import com.lightledger.common.PageResult;
import com.lightledger.entity.ArCustomer;
import com.lightledger.mapper.ArCustomerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ArCustomerService {

    private final ArCustomerMapper arCustomerMapper;

    public PageResult<ArCustomer> getCustomerList(String keyword, String status, Integer page, Integer pageSize) {
        com.mybatisflex.core.query.QueryWrapper queryWrapper = com.mybatisflex.core.query.QueryWrapper.create();
        
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.where("(name LIKE ? OR code LIKE ? OR contact_person LIKE ?)", 
                "%" + keyword + "%", "%" + keyword + "%", "%" + keyword + "%");
        }
        
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        List<ArCustomer> list = arCustomerMapper.selectListByQuery(queryWrapper);
        
        // 设置应收余额（模拟数据，后续可以从ar_invoices表计算）
        for (ArCustomer customer : list) {
            customer.setUnpaidAmount(BigDecimal.valueOf(0)); // 简化实现，后续可以从ar_invoices表计算
        }
        
        Long total = arCustomerMapper.selectCountByQuery(queryWrapper);
        return PageResult.of(list, total != null ? total : 0L, page, pageSize);
    }

    /**
     * 根据ID获取客户详情
     */
    public ArCustomer getCustomerById(Long id) {
        ArCustomer customer = arCustomerMapper.selectOneById(id);
        if (customer == null) {
            throw new com.lightledger.common.exception.BusinessException(404, "客户不存在");
        }
        
        // 设置应收余额（简化实现，后续可以从invoices表计算）
        customer.setUnpaidAmount(BigDecimal.ZERO);
        
        return customer;
    }

    /**
     * 创建客户
     */
    @Transactional
    public ArCustomer createCustomer(ArCustomer customer, String username) {
        // 检查编码是否已存在
        ArCustomer existing = arCustomerMapper.selectOneByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("code", customer.getCode())
        );
        if (existing != null) {
            throw new com.lightledger.common.exception.BusinessException(400, "客户编号已存在");
        }

        // 设置默认值
        if (customer.getStatus() == null || customer.getStatus().isEmpty()) {
            customer.setStatus("active");
        }
        customer.setCreatedAt(new Date());
        customer.setCreatedBy(username);

        arCustomerMapper.insert(customer);
        return customer;
    }

    /**
     * 更新客户
     */
    @Transactional
    public ArCustomer updateCustomer(Long id, ArCustomer customer, String username) {
        ArCustomer existing = arCustomerMapper.selectOneById(id);
        if (existing == null) {
            throw new com.lightledger.common.exception.BusinessException(404, "客户不存在");
        }

        // 检查编码是否被其他客户使用
        if (customer.getCode() != null && !customer.getCode().equals(existing.getCode())) {
            ArCustomer existingCode = arCustomerMapper.selectOneByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                    .eq("code", customer.getCode())
                    .ne("id", id)
            );
            if (existingCode != null) {
                throw new com.lightledger.common.exception.BusinessException(400, "客户编号已存在");
            }
        }

        customer.setId(id);
        customer.setUpdatedAt(new Date());
        customer.setUpdatedBy(username);

        arCustomerMapper.update(customer);
        return arCustomerMapper.selectOneById(id);
    }

    /**
     * 删除客户
     */
    @Transactional
    public void deleteCustomer(Long id) {
        ArCustomer customer = arCustomerMapper.selectOneById(id);
        if (customer == null) {
            throw new com.lightledger.common.exception.BusinessException(404, "客户不存在");
        }

        // 可以添加业务校验，比如检查是否有未结清的发票等
        // 这里简化处理，直接删除

        arCustomerMapper.deleteById(id);
    }
}



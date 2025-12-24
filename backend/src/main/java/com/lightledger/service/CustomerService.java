package com.lightledger.service;

import com.lightledger.common.PageResult;
import com.lightledger.entity.Bill;
import com.lightledger.entity.Customer;
import com.lightledger.mapper.BillMapper;
import com.lightledger.mapper.CustomerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerMapper customerMapper;
    private final BillMapper billMapper;

    public PageResult<Customer> getCustomerList(String keyword, String status, Integer page, Integer pageSize) {
        com.mybatisflex.core.query.QueryWrapper queryWrapper = com.mybatisflex.core.query.QueryWrapper.create();
        
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.where("(name LIKE ? OR code LIKE ? OR contact_person LIKE ?)", 
                "%" + keyword + "%", "%" + keyword + "%", "%" + keyword + "%");
        }
        
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        List<Customer> list = customerMapper.selectListByQuery(queryWrapper);
        
        // 计算应付余额（查询该供应商的账单）
        for (Customer customer : list) {
            List<Bill> bills = billMapper.selectListByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                    .eq("vendor_id", customer.getId())
                    .ne("status", "paid")
            );
            BigDecimal unpaid = bills.stream()
                .map(Bill::getUnpaidAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            customer.setUnpaidAmount(unpaid);
        }
        
        Long total = customerMapper.selectCountByQuery(queryWrapper);
        return PageResult.of(list, total != null ? total : 0L, page, pageSize);
    }

    public Customer getCustomerById(Long id) {
        Customer customer = customerMapper.selectOneById(id);
        if (customer == null) {
            throw new com.lightledger.common.exception.BusinessException(404, "供应商不存在");
        }
        
        // 计算应付余额
        List<Bill> bills = billMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("vendor_id", customer.getId())
                .ne("status", "paid")
        );
        BigDecimal unpaid = bills.stream()
            .map(Bill::getUnpaidAmount)
            .filter(amount -> amount != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        customer.setUnpaidAmount(unpaid);
        
        return customer;
    }

    public Customer createCustomer(Customer customer, String username) {
        // 如果没有提供code，自动生成
        if (customer.getCode() == null || customer.getCode().isEmpty()) {
            customer.setCode("VENDOR" + System.currentTimeMillis() % 1000000);
        }
        
        // 检查编码是否已存在
        Customer existing = customerMapper.selectOneByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("code", customer.getCode())
        );
        if (existing != null) {
            throw new com.lightledger.common.exception.BusinessException(400, "供应商编号已存在");
        }
        
        // 设置默认值
        if (customer.getStatus() == null || customer.getStatus().isEmpty()) {
            customer.setStatus("active");
        }
        customer.setCreatedAt(new Date());
        customer.setCreatedBy(username);
        customerMapper.insert(customer);
        return customer;
    }

    public Customer updateCustomer(Long id, Customer customer, String username) {
        Customer existing = customerMapper.selectOneById(id);
        if (existing == null) {
            throw new com.lightledger.common.exception.BusinessException(404, "供应商不存在");
        }
        
        // 检查编码是否被其他供应商使用
        if (customer.getCode() != null && !customer.getCode().equals(existing.getCode())) {
            Customer existingCode = customerMapper.selectOneByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                    .eq("code", customer.getCode())
                    .ne("id", id)
            );
            if (existingCode != null) {
                throw new com.lightledger.common.exception.BusinessException(400, "供应商编号已存在");
            }
        }
        
        customer.setId(id);
        customer.setUpdatedAt(new Date());
        customer.setUpdatedBy(username);
        customerMapper.update(customer);
        return customerMapper.selectOneById(id);
    }

    public void deleteCustomer(Long id) {
        // 检查是否有未结清账单
        Long count = billMapper.selectCountByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("vendor_id", id)
                .ne("status", "paid")
        );
        if (count != null && count > 0) {
            throw new com.lightledger.common.exception.BusinessException("供应商存在未结清账单，无法删除");
        }
        customerMapper.deleteById(id);
    }
}



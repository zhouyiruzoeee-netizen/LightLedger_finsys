package com.lightledger.service;

import com.lightledger.common.PageResult;
import com.lightledger.common.exception.BusinessException;
import com.lightledger.entity.Bill;
import com.lightledger.entity.BillLineItem;
import com.lightledger.mapper.BillLineItemMapper;
import com.lightledger.mapper.BillMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BillService {

    private final BillMapper billMapper;
    private final BillLineItemMapper billLineItemMapper;

    public PageResult<Bill> getBillList(String keyword, String status, Integer page, Integer pageSize) {
        int offset = (page - 1) * pageSize;
        List<Bill> list = billMapper.selectListWithVendorName(keyword, status, offset, pageSize);
        
        // 加载行项目
        for (Bill bill : list) {
            List<BillLineItem> lineItems = billLineItemMapper.selectListByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                    .eq("bill_id", bill.getId())
            );
            bill.setLineItems(lineItems);
        }
        
        // 统计总数
        Long total = billMapper.countByQuery(keyword, status);
        return PageResult.of(list, total != null ? total : 0L, page, pageSize);
    }
    
    public Bill getBillById(Long id) {
        Bill bill = billMapper.selectByIdWithVendorName(id);
        if (bill == null) {
            throw new BusinessException(404, "账单不存在");
        }
        
        // 加载行项目
        List<BillLineItem> lineItems = billLineItemMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("bill_id", bill.getId())
        );
        bill.setLineItems(lineItems);
        
        return bill;
    }
    
    @Transactional
    public Bill createBill(Bill bill, List<BillLineItem> lineItems, String username) {
        System.out.println("=== 开始创建账单 ===");
        System.out.println("vendorId: " + bill.getVendorId());
        System.out.println("billNo: " + bill.getBillNo());
        System.out.println("dueDate: " + bill.getDueDate());
        System.out.println("lineItems count: " + (lineItems != null ? lineItems.size() : 0));
        
        // 生成账单号
        if (bill.getBillNo() == null || bill.getBillNo().isEmpty()) {
            bill.setBillNo("BILL-" + System.currentTimeMillis());
        }
        
        // 计算总金额（使用前端已计算好的 amount，包含税额）
        BigDecimal totalAmount = lineItems.stream()
            .map(item -> item.getAmount() != null ? item.getAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        System.out.println("totalAmount: " + totalAmount);
        
        bill.setTotalAmount(totalAmount);
        bill.setPaidAmount(BigDecimal.ZERO);
        bill.setUnpaidAmount(totalAmount);
        // 如果没有指定状态，默认为 draft
        if (bill.getStatus() == null || bill.getStatus().isEmpty()) {
            bill.setStatus("draft");
        }
        bill.setCreatedAt(new Date());
        bill.setCreatedBy(username);
        
        // 保存账单
        billMapper.insert(bill);
        System.out.println("账单已保存，ID: " + bill.getId());
        
        // 保存行项目
        for (BillLineItem item : lineItems) {
            item.setBillId(bill.getId());
            item.setCreatedAt(new Date());
            billLineItemMapper.insert(item);
            System.out.println("  行项目已保存: " + item.getDescription() + ", amount: " + item.getAmount());
        }
        
        System.out.println("=== 账单创建完成 ===");
        
        // 返回时重新查询（带供应商名称）
        return getBillById(bill.getId());
    }
    
    @Transactional
    public Bill updateBill(Long id, Bill bill, List<BillLineItem> lineItems, String username) {
        Bill existing = billMapper.selectOneById(id);
        if (existing == null) {
            throw new BusinessException(404, "账单不存在");
        }
        
        // 草稿状态或确认状态（pending）可以编辑
        if (!"draft".equals(existing.getStatus()) && !"pending".equals(existing.getStatus())) {
            throw new BusinessException(400, "只有草稿状态或待付款状态的账单可以编辑");
        }
        
        // 更新账单基本信息
        existing.setVendorId(bill.getVendorId());
        existing.setDueDate(bill.getDueDate());
        
        // 重新计算总金额
        BigDecimal subtotal = lineItems.stream()
            .map(item -> item.getAmount() != null ? item.getAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal taxAmount = subtotal.multiply(BigDecimal.valueOf(0.13));
        BigDecimal totalAmount = subtotal.add(taxAmount);
        
        existing.setTotalAmount(totalAmount);
        existing.setUnpaidAmount(totalAmount.subtract(existing.getPaidAmount()));
        existing.setUpdatedAt(new Date());
        existing.setUpdatedBy(username);
        
        billMapper.update(existing);
        
        // 删除旧的行项目
        billLineItemMapper.deleteByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("bill_id", id)
        );
        
        // 保存新的行项目
        for (BillLineItem item : lineItems) {
            item.setBillId(id);
            item.setCreatedAt(new Date());
            billLineItemMapper.insert(item);
        }
        
        return getBillById(id);
    }
    
    @Transactional
    public void deleteBill(Long id, String username) {
        Bill bill = billMapper.selectOneById(id);
        if (bill == null) {
            throw new BusinessException(404, "账单不存在");
        }
        
        // 只有草稿状态可以删除
        if (!"draft".equals(bill.getStatus())) {
            throw new BusinessException(400, "只有草稿状态的账单可以删除");
        }
        
        // 删除行项目
        billLineItemMapper.deleteByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("bill_id", id)
        );
        
        // 删除账单
        billMapper.deleteById(id);
    }
    
    @Transactional
    public Bill submitBill(Long id, String username) {
        Bill bill = billMapper.selectOneById(id);
        if (bill == null) {
            throw new BusinessException(404, "账单不存在");
        }
        
        if (!"draft".equals(bill.getStatus())) {
            throw new BusinessException(400, "只有草稿状态的账单可以提交");
        }
        
        bill.setStatus("pending");
        bill.setUpdatedAt(new Date());
        bill.setUpdatedBy(username);
        billMapper.update(bill);
        
        return getBillById(id);
    }
    
    @Transactional
    public Bill cancelBill(Long id, String username) {
        Bill bill = billMapper.selectOneById(id);
        if (bill == null) {
            throw new BusinessException(404, "账单不存在");
        }
        
        if ("paid".equals(bill.getStatus())) {
            throw new BusinessException(400, "已付款的账单不能作废");
        }
        
        bill.setStatus("draft");
        bill.setUpdatedAt(new Date());
        bill.setUpdatedBy(username);
        billMapper.update(bill);
        
        return getBillById(id);
    }
}

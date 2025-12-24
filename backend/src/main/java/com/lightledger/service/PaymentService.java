package com.lightledger.service;

import com.lightledger.common.PageResult;
import com.lightledger.common.exception.BusinessException;
import com.lightledger.dto.request.PaymentCreateRequest;
import com.lightledger.entity.*;
import com.lightledger.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentMapper paymentMapper;
    private final BillMapper billMapper;
    private final CustomerMapper customerMapper;
    private final TransactionMapper transactionMapper;
    private final SplitMapper splitMapper;
    private final AccountMapper accountMapper;

    public PageResult<Payment> getPaymentList(Integer page, Integer pageSize) {
        com.mybatisflex.core.query.QueryWrapper queryWrapper = com.mybatisflex.core.query.QueryWrapper.create();
        queryWrapper.orderBy("created_at", false);
        
        int offset = (page - 1) * pageSize;
        List<Payment> list = paymentMapper.selectListByQuery(queryWrapper.limit(offset, pageSize));
        
        // 填充账单信息
        for (Payment payment : list) {
            Bill bill = billMapper.selectOneById(payment.getInvoiceId());
            if (bill != null) {
                payment.setInvoiceNo(bill.getBillNo());
                Customer vendor = customerMapper.selectOneById(bill.getVendorId());
                if (vendor != null) {
                    payment.setVendorName(vendor.getName());
                }
            }
        }
        
        Long total = paymentMapper.selectCountByQuery(queryWrapper);
        return PageResult.of(list, total != null ? total : 0L, page, pageSize);
    }
    
    public List<Bill> getPendingBills(Long vendorId, String status) {
        System.out.println("=== getPendingBills 开始 ===");
        System.out.println("vendorId: " + vendorId);
        System.out.println("status: " + status);
        
        com.mybatisflex.core.query.QueryWrapper queryWrapper = com.mybatisflex.core.query.QueryWrapper.create();
        
        if (vendorId != null) {
            queryWrapper.eq("vendor_id", vendorId);
        }
        
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        } else {
            // 默认查询未完全付款的账单
            queryWrapper.in("status", "pending", "partial", "draft");
        }
        
        queryWrapper.orderBy("due_date", true);
        
        List<Bill> bills = billMapper.selectListByQuery(queryWrapper);
        System.out.println("查询到的账单数量: " + bills.size());
        
        // 填充供应商名称
        for (Bill bill : bills) {
            Customer vendor = customerMapper.selectOneById(bill.getVendorId());
            if (vendor != null) {
                bill.setVendorName(vendor.getName());
                System.out.println("  账单: " + bill.getBillNo() + 
                                 ", 供应商: " + vendor.getName() + 
                                 ", 状态: " + bill.getStatus() + 
                                 ", 待付: " + bill.getUnpaidAmount());
            }
        }
        
        System.out.println("=== getPendingBills 完成 ===\n");
        return bills;
    }
    
    @Transactional
    public Payment createPayment(PaymentCreateRequest request, String username) {
        System.out.println("=== 开始创建付款记录 ===");
        System.out.println("账单ID: " + request.getInvoiceId());
        System.out.println("付款金额: " + request.getAmount());
        
        // 验证账单
        Bill bill = billMapper.selectOneById(request.getInvoiceId());
        if (bill == null) {
            throw new BusinessException(404, "账单不存在");
        }
        
        System.out.println("账单编号: " + bill.getBillNo());
        System.out.println("账单状态: " + bill.getStatus());
        System.out.println("账单总额: " + bill.getTotalAmount());
        System.out.println("已付金额: " + bill.getPaidAmount());
        System.out.println("待付金额: " + bill.getUnpaidAmount());
        
        if ("paid".equals(bill.getStatus())) {
            throw new BusinessException(400, "账单已全部付款");
        }
        
        // 验证付款金额
        BigDecimal unpaidAmount = bill.getUnpaidAmount() != null ? bill.getUnpaidAmount() : bill.getTotalAmount();
        if (request.getAmount().compareTo(unpaidAmount) > 0) {
            throw new BusinessException(400, "付款金额不能超过待付款金额");
        }

        // 创建付款记录
        Payment payment = new Payment();
        payment.setInvoiceId(request.getInvoiceId());
        payment.setPaymentDate(request.getPaymentDate() != null ? request.getPaymentDate() : new Date());
        payment.setPaymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "bank_transfer");
        payment.setAccountId(request.getAccountId());
        payment.setAmount(request.getAmount());
        payment.setStatus("completed");
        payment.setCreatedAt(new Date());
        payment.setCreatedBy(username);
        
        paymentMapper.insert(payment);
        System.out.println("付款记录已保存，ID: " + payment.getId());
        
        // 更新账单金额和状态
        BigDecimal newPaidAmount = bill.getPaidAmount() != null 
            ? bill.getPaidAmount().add(request.getAmount())
            : request.getAmount();
        BigDecimal newUnpaidAmount = bill.getTotalAmount().subtract(newPaidAmount);
        
        bill.setPaidAmount(newPaidAmount);
        bill.setUnpaidAmount(newUnpaidAmount);
        
        // 更新状态
        String oldStatus = bill.getStatus();
        if (newUnpaidAmount.compareTo(BigDecimal.ZERO) <= 0) {
            bill.setStatus("paid");
        } else {
            bill.setStatus("partial");
        }
        
        System.out.println("更新账单状态: " + oldStatus + " -> " + bill.getStatus());
        System.out.println("新已付金额: " + newPaidAmount);
        System.out.println("新待付金额: " + newUnpaidAmount);
        
        bill.setUpdatedAt(new Date());
        bill.setUpdatedBy(username);
        billMapper.update(bill);
        
        // 创建会计分录：应付账款付款
        // 借：应付账款（liability类科目）
        // 贷：银行存款/现金（asset类科目）
        createPaymentJournalEntry(bill, request, username);
        
        System.out.println("=== 付款记录创建完成 ===\n");
        
        return payment;
    }
    
    /**
     * 创建付款的会计分录
     */
    private void createPaymentJournalEntry(Bill bill, PaymentCreateRequest request, String username) {
        System.out.println("=== 创建付款会计分录 ===");
        
        // 查找应付账款科目（200101）
        Account apAccount = accountMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("code", "200101")
        ).stream().findFirst().orElse(null);
        
        if (apAccount == null) {
            System.out.println("警告：找不到应付账款科目(200101)，跳过会计分录创建");
            return;
        }
        
        // 查找付款科目（银行存款或现金）
        Account paymentAccount = null;
        if (request.getAccountId() != null) {
            paymentAccount = accountMapper.selectOneById(request.getAccountId());
        }
        
        // 如果没有指定付款科目，默认使用银行存款（100102）
        if (paymentAccount == null) {
            paymentAccount = accountMapper.selectListByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                    .eq("code", "100102")
            ).stream().findFirst().orElse(null);
        }
        
        if (paymentAccount == null) {
            System.out.println("警告：找不到付款科目，跳过会计分录创建");
            return;
        }
        
        // 创建交易
        Transaction transaction = new Transaction();
        transaction.setDate(request.getPaymentDate() != null ? request.getPaymentDate() : new Date());
        transaction.setReference("PAY-" + bill.getBillNo() + "-" + System.currentTimeMillis());
        transaction.setDescription("付款 - " + bill.getBillNo());
        transaction.setCurrency("CNY");
        transaction.setStatus("posted"); // 直接过账
        transaction.setCreatedAt(new Date());
        transaction.setCreatedBy(username);
        
        transactionMapper.insert(transaction);
        System.out.println("交易已创建，ID: " + transaction.getId());
        
        // 创建分录1：借：应付账款
        Split split1 = new Split();
        split1.setTransactionId(transaction.getId());
        split1.setAccountId(apAccount.getId());
        split1.setDescription("支付应付账款 - " + bill.getBillNo());
        split1.setDebit(request.getAmount());
        split1.setCredit(BigDecimal.ZERO);
        split1.setAmount(request.getAmount());
        split1.setCreatedAt(new Date());
        split1.setCreatedBy(username);
        splitMapper.insert(split1);
        
        // 创建分录2：贷：银行存款/现金
        Split split2 = new Split();
        split2.setTransactionId(transaction.getId());
        split2.setAccountId(paymentAccount.getId());
        split2.setDescription("付款 - " + paymentAccount.getName());
        split2.setDebit(BigDecimal.ZERO);
        split2.setCredit(request.getAmount());
        split2.setAmount(request.getAmount().negate());
        split2.setCreatedAt(new Date());
        split2.setCreatedBy(username);
        splitMapper.insert(split2);
        
        System.out.println("会计分录已创建：");
        System.out.println("  借：" + apAccount.getCode() + " " + apAccount.getName() + " " + request.getAmount());
        System.out.println("  贷：" + paymentAccount.getCode() + " " + paymentAccount.getName() + " " + request.getAmount());
        System.out.println("=== 付款会计分录创建完成 ===\n");
    }
}




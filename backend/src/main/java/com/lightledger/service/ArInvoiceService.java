package com.lightledger.service;

import com.lightledger.common.PageResult;
import com.lightledger.common.exception.BusinessException;
import com.lightledger.entity.Invoice;
import com.lightledger.entity.InvoiceLineItem;
import com.lightledger.mapper.InvoiceLineItemMapper;
import com.lightledger.mapper.InvoiceMapper;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 应收发票服务
 * 注意：当前使用 invoices 表，通过 vendor_id 字段存储 customer_id（客户ID）
 * 未来可以考虑创建独立的 ar_invoices 表
 */
@Service
@RequiredArgsConstructor
public class ArInvoiceService {

    private final InvoiceMapper invoiceMapper;
    private final InvoiceLineItemMapper invoiceLineItemMapper;

    public PageResult<Invoice> getInvoiceList(String keyword, String status, Integer page, Integer pageSize) {
        int offset = (page - 1) * pageSize;
        
        // 使用自定义查询方法，通过 JOIN 获取客户名称
        List<Invoice> list = invoiceMapper.selectListWithCustomerName(keyword, status, offset, pageSize);
        
        // 加载行项目
        for (Invoice invoice : list) {
            List<InvoiceLineItem> lineItems = invoiceLineItemMapper.selectListByQuery(
                    QueryWrapper.create().eq("invoice_id", invoice.getId())
            );
            invoice.setLineItems(lineItems);
        }
        
        // 统计总数
        Long total = invoiceMapper.countByQuery(keyword, status);
        return PageResult.of(list, total != null ? total : 0L, page, pageSize);
    }
    
    public Invoice getInvoiceById(Long id) {
        // 使用自定义查询方法，通过 JOIN 获取客户名称
        Invoice invoice = invoiceMapper.selectByIdWithCustomerName(id);
        if (invoice == null) {
            throw new BusinessException(404, "发票不存在");
        }
        
        // 加载行项目
        List<InvoiceLineItem> lineItems = invoiceLineItemMapper.selectListByQuery(
                QueryWrapper.create().eq("invoice_id", invoice.getId())
        );
        invoice.setLineItems(lineItems);
        
        return invoice;
    }
    
    @Transactional
    public Invoice createInvoice(Invoice invoice, List<InvoiceLineItem> lineItems, String username) {
        // 生成发票号
        if (invoice.getInvoiceNo() == null || invoice.getInvoiceNo().isEmpty()) {
            invoice.setInvoiceNo("INV-" + System.currentTimeMillis());
        }
        
        // 设置发票日期（如果没有提供，使用当前日期）
        if (invoice.getInvoiceDate() == null) {
            invoice.setInvoiceDate(new Date());
        }
        
        // 计算总金额
        BigDecimal subtotal = lineItems.stream()
                .map(item -> item.getAmount() != null ? item.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        invoice.setTotalAmount(subtotal);
        invoice.setPaidAmount(BigDecimal.ZERO);
        invoice.setUnpaidAmount(subtotal);
        invoice.setStatus("draft");
        invoice.setCreatedAt(new Date());
        invoice.setCreatedBy(username);
        
        // 保存发票
        invoiceMapper.insert(invoice);
        
        // 保存行项目
        for (InvoiceLineItem item : lineItems) {
            item.setInvoiceId(invoice.getId());
            item.setCreatedAt(new Date());
            invoiceLineItemMapper.insert(item);
        }
        
        return getInvoiceById(invoice.getId());
    }
    
    @Transactional
    public Invoice updateInvoice(Long id, Invoice invoice, List<InvoiceLineItem> lineItems, String username) {
        Invoice existing = invoiceMapper.selectOneById(id);
        if (existing == null) {
            throw new BusinessException(404, "发票不存在");
        }
        
        // 草稿状态或确认状态（pending）可以编辑
        if (!"draft".equals(existing.getStatus()) && !"pending".equals(existing.getStatus())) {
            throw new BusinessException(400, "只有草稿状态或待处理状态的发票可以编辑");
        }
        
        // 更新发票基本信息
        existing.setCustomerId(invoice.getCustomerId());
        existing.setInvoiceDate(invoice.getInvoiceDate());
        existing.setDueDate(invoice.getDueDate());
        
        // 重新计算总金额
        BigDecimal subtotal = lineItems.stream()
                .map(item -> item.getAmount() != null ? item.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        existing.setTotalAmount(subtotal);
        existing.setUnpaidAmount(subtotal.subtract(existing.getPaidAmount()));
        existing.setUpdatedAt(new Date());
        existing.setUpdatedBy(username);
        
        invoiceMapper.update(existing);
        
        // 删除旧的行项目
        invoiceLineItemMapper.deleteByQuery(
                QueryWrapper.create().eq("invoice_id", id)
        );
        
        // 保存新的行项目
        for (InvoiceLineItem item : lineItems) {
            item.setInvoiceId(id);
            item.setCreatedAt(new Date());
            invoiceLineItemMapper.insert(item);
        }
        
        return getInvoiceById(id);
    }
    
    @Transactional
    public void deleteInvoice(Long id, String username) {
        Invoice invoice = invoiceMapper.selectOneById(id);
        if (invoice == null) {
            throw new BusinessException(404, "发票不存在");
        }
        
        // 只有草稿状态可以删除
        if (!"draft".equals(invoice.getStatus())) {
            throw new BusinessException(400, "只有草稿状态的发票可以删除");
        }
        
        // 删除行项目
        invoiceLineItemMapper.deleteByQuery(
                QueryWrapper.create().eq("invoice_id", id)
        );
        
        // 删除发票
        invoiceMapper.deleteById(id);
    }
    
    @Transactional
    public Invoice submitInvoice(Long id, String username) {
        Invoice existing = invoiceMapper.selectOneById(id);
        if (existing == null) {
            throw new BusinessException(404, "发票不存在");
        }
        
        if (!"draft".equals(existing.getStatus())) {
            throw new BusinessException(400, "只有草稿状态的发票可以提交");
        }
        
        existing.setStatus("pending");
        existing.setUpdatedAt(new Date());
        existing.setUpdatedBy(username);
        
        invoiceMapper.update(existing);
        
        return getInvoiceById(id);
    }
    
    @Transactional
    public Invoice cancelInvoice(Long id, String username) {
        Invoice existing = invoiceMapper.selectOneById(id);
        if (existing == null) {
            throw new BusinessException(404, "发票不存在");
        }
        
        if (!"pending".equals(existing.getStatus()) && !"partial".equals(existing.getStatus())) {
            throw new BusinessException(400, "只有待收款或部分收款状态的发票可以取消");
        }
        
        existing.setStatus("draft");
        existing.setUpdatedAt(new Date());
        existing.setUpdatedBy(username);
        
        invoiceMapper.update(existing);
        
        return getInvoiceById(id);
    }
}


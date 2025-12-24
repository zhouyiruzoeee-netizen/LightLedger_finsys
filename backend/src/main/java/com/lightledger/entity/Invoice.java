package com.lightledger.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Table("invoices")
public class Invoice {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private String invoiceNo;
    private Long customerId;
    private Date invoiceDate;
    private Date dueDate;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal unpaidAmount;
    private String status;
    private Date createdAt;
    private String createdBy;
    private Date updatedAt;
    private String updatedBy;

    @Column(ignore = true)
    // 前端需要的字段（不映射到数据库，通过JOIN查询）
    private String customerName;
    @Column(ignore = true)
    // 前端需要的字段（不映射到数据库，通过关联查询）
    private List<InvoiceLineItem> lineItems;
}




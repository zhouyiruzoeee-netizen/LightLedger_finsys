package com.lightledger.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@Table("invoice_line_items")
public class InvoiceLineItem {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long invoiceId;
    private String description;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal amount;
    private String accountCode; // 收入科目编码
    private Date createdAt;
}




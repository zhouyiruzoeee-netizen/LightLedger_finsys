package com.lightledger.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Table("bill_line_items")
public class BillLineItem {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long billId;
    private String description;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal amount;
    private String accountCode; // 费用科目编码
    private Date createdAt;
}


package com.lightledger.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@Table("payments")
public class Payment {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long invoiceId;
    private Date paymentDate;
    private String paymentMethod;
    private Long accountId;
    private BigDecimal amount;
    private String status;
    private Date createdAt;
    private String createdBy;
    
    // 前端需要的字段（不映射到数据库）
    @Column(ignore = true)
    private String invoiceNo;
    
    @Column(ignore = true)
    private String vendorName;
}








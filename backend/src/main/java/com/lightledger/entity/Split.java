package com.lightledger.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Table("splits")
public class Split {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long transactionId;
    private Long accountId;
    private String description;
    private BigDecimal amount;
    private BigDecimal debit;
    private BigDecimal credit;
    private BigDecimal taxRate;
    private String department;
    private Date createdAt;
    private String createdBy;
    
    @Column(ignore = true)
    // 前端需要的字段（不映射到数据库，通过关联查询填充）
    private String accountCode;
    
    @Column(ignore = true)
    // 前端需要的字段（不映射到数据库，通过关联查询填充）
    private String accountName;
}






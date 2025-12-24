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
@Table("accounts")
public class Account {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private String code;
    private String name;
    private String type;
    private Long parentId;
    private Integer level;
    private String currency;
    
    // 余额字段：从 splits 表动态计算，不映射到数据库
    // 如果数据库还有 balance 列，使用 @Column(ignore = true) 忽略它
    @Column(ignore = true)
    private BigDecimal balance;
    
    private String status;
    private Date createdAt;
    private String createdBy;
    private Date updatedAt;
    private String updatedBy;
    
    // 前端需要的字段（不映射到数据库）
    @Column(ignore = true)
    private List<Account> children;
}






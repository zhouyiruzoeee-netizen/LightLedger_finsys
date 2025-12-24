package com.lightledger.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
@Table("transactions")
public class Transaction {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Date date;
    private String reference;
    private String description;
    private String currency;
    private String status;
    private Date createdAt;
    private String createdBy;
    private Date updatedAt;
    private String updatedBy;
    
    // 前端需要的字段（不映射到数据库）
    private List<Split> items;
}






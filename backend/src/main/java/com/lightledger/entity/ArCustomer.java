package com.lightledger.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Table("customers")
public class ArCustomer {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private String code;
    private String name;
    private String contactPerson;
    private String contactPhone;
    private String contactEmail;
    private String paymentTerms;
    private String status;
    private Date createdAt;
    private String createdBy;
    private Date updatedAt;
    private String updatedBy;

    @Column(ignore = true)
    // 前端需要的字段（不映射到数据库，通过计算得出）
    private BigDecimal unpaidAmount;
}






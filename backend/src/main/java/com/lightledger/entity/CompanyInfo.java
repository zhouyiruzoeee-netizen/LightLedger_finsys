package com.lightledger.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@Table("company_info")
public class CompanyInfo {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private String name;
    private String taxId;
    private String scale;
    private BigDecimal registeredCapital;
    private String legalPerson;
    private String contactPhone;
    private String address;
    private Date createdAt;
    private Date updatedAt;
}






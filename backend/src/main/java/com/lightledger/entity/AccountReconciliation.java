package com.lightledger.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Table("account_reconciliations")
public class AccountReconciliation {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long accountId;
    private Date reconcileDate;
    private BigDecimal beginningBalance;
    private BigDecimal endingBalance;
    private BigDecimal calculatedBalance;
    private BigDecimal difference;
    private String status;
    private Date createdAt;
    private String createdBy;
    private Date updatedAt;
    private String updatedBy;
}


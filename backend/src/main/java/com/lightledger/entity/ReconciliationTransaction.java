package com.lightledger.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.util.Date;

@Data
@Table("reconciliation_transactions")
public class ReconciliationTransaction {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long reconciliationId;
    private Long transactionId;
    private Long splitId;
    private Boolean selected;
    private Date createdAt;
}


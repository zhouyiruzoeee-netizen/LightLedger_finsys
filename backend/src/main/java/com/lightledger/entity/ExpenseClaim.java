package com.lightledger.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@Table("expense_claims")
public class ExpenseClaim {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private String claimNo;
    private String title;
    private String employee;
    private String department;
    private Date date;
    private BigDecimal amount;
    private String status;
    private String approver;
    private Date approvalDate;
    private Date createdAt;
    private String createdBy;
    private Date updatedAt;
    private String updatedBy;
}






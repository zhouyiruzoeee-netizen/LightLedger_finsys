package com.lightledger.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyIncomeExpenseResponse {
    private String month;  // 月份，如 "2024-01", "2024-02"
    private String monthLabel;  // 月份标签，如 "1月", "2月"
    private BigDecimal income;  // 收入
    private BigDecimal expense;  // 费用
    private BigDecimal total;  // 合计
}


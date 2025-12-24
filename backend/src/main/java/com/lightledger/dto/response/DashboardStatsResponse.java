package com.lightledger.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {
    private BigDecimal revenue;
    private Double revenueChange;
    private BigDecimal cost;
    private Double costChange;
    private BigDecimal profit;
    private Double profitChange;
    private BigDecimal cashFlow;
    private Double cashFlowChange;
    private BigDecimal receivable;
    private BigDecimal payable;
    private Integer pendingItems;
}






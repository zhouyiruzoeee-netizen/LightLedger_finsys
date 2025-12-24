package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.dto.response.DashboardStatsResponse;
import com.lightledger.dto.response.MonthlyIncomeExpenseResponse;
import com.lightledger.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ApiResult<DashboardStatsResponse> getSummary() {
        DashboardStatsResponse response = dashboardService.getSummary();
        return ApiResult.success(response);
    }
    
    @GetMapping("/monthly-income-expense")
    public ApiResult<List<MonthlyIncomeExpenseResponse>> getMonthlyIncomeExpense() {
        List<MonthlyIncomeExpenseResponse> response = dashboardService.getMonthlyIncomeExpense();
        return ApiResult.success(response);
    }
}






package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.common.PageResult;
import com.lightledger.entity.Report;
import com.lightledger.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Date;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportsController {

    private final ReportService reportService;

    @GetMapping
    public ApiResult<PageResult<Report>> getReportList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Report> result = reportService.getReportList(page, pageSize);
        return ApiResult.success(result);
    }

    /**
     * 生成资产负债表
     * 
     * @param reportDate 报表日期（格式：yyyy-MM-dd）
     * @return 资产负债表数据
     */
    @GetMapping("/balance-sheet")
    public ApiResult<ReportService.BalanceSheetData> generateBalanceSheet(
            @RequestParam(required = false) String reportDate) {
        try {
            Date date = reportDate != null ? new SimpleDateFormat("yyyy-MM-dd").parse(reportDate) : new Date();
            ReportService.BalanceSheetData data = reportService.generateBalanceSheet(date);
            return ApiResult.success(data);
        } catch (Exception e) {
            return ApiResult.error(400, "日期格式错误，请使用 yyyy-MM-dd 格式");
        }
    }

    /**
     * 生成利润表
     * 
     * @param startDate 开始日期（格式：yyyy-MM-dd）
     * @param endDate 结束日期（格式：yyyy-MM-dd）
     * @return 利润表数据
     */
    @GetMapping("/income-statement")
    public ApiResult<ReportService.IncomeStatementData> generateIncomeStatement(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date start = startDate != null ? sdf.parse(startDate) : new Date(System.currentTimeMillis() - 365L * 24 * 60 * 60 * 1000);
            Date end = endDate != null ? sdf.parse(endDate) : new Date();
            ReportService.IncomeStatementData data = reportService.generateIncomeStatement(start, end);
            return ApiResult.success(data);
        } catch (Exception e) {
            return ApiResult.error(400, "日期格式错误，请使用 yyyy-MM-dd 格式");
        }
    }

    /**
     * 生成现金流量表
     * 
     * @param startDate 开始日期（格式：yyyy-MM-dd）
     * @param endDate 结束日期（格式：yyyy-MM-dd）
     * @return 现金流量表数据
     */
    @GetMapping("/cash-flow-statement")
    public ApiResult<ReportService.CashFlowStatementData> generateCashFlowStatement(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date start = startDate != null ? sdf.parse(startDate) : new Date(System.currentTimeMillis() - 365L * 24 * 60 * 60 * 1000);
            Date end = endDate != null ? sdf.parse(endDate) : new Date();
            ReportService.CashFlowStatementData data = reportService.generateCashFlowStatement(start, end);
            return ApiResult.success(data);
        } catch (Exception e) {
            return ApiResult.error(400, "日期格式错误，请使用 yyyy-MM-dd 格式");
        }
    }

    /**
     * 生成所有者权益表
     * 
     * @param startDate 开始日期（格式：yyyy-MM-dd）
     * @param endDate 结束日期（格式：yyyy-MM-dd）
     * @return 所有者权益表数据
     */
    @GetMapping("/equity-statement")
    public ApiResult<ReportService.EquityStatementData> generateEquityStatement(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date start = startDate != null ? sdf.parse(startDate) : new Date(System.currentTimeMillis() - 365L * 24 * 60 * 60 * 1000);
            Date end = endDate != null ? sdf.parse(endDate) : new Date();
            ReportService.EquityStatementData data = reportService.generateEquityStatement(start, end);
            return ApiResult.success(data);
        } catch (Exception e) {
            return ApiResult.error(400, "日期格式错误，请使用 yyyy-MM-dd 格式");
        }
    }
}






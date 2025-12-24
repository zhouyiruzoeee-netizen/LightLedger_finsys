package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.entity.AccountReconciliation;
import com.lightledger.service.GlReconcileService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/gl/reconcile")
@RequiredArgsConstructor
public class GlReconcileController {

    private final GlReconcileService reconcileService;

    /**
     * 获取对账数据
     * 
     * @param accountId 科目ID
     * @param reconcileDate 对账日期
     * @return 对账数据
     */
    @GetMapping
    public ApiResult<GlReconcileService.ReconcileData> getReconcileData(
            @RequestParam Long accountId,
            @RequestParam String reconcileDate) {
        try {
            // 解析日期字符串
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
            Date date = sdf.parse(reconcileDate);
            
            GlReconcileService.ReconcileData data = reconcileService.getReconcileData(accountId, date);
            return ApiResult.success(data);
        } catch (Exception e) {
            return ApiResult.error(400, "日期格式错误，请使用 yyyy-MM-dd 格式");
        }
    }

    /**
     * 确认对账
     * 
     * @param request 对账请求
     * @param authentication 认证信息
     * @return 对账记录
     */
    @PostMapping("/confirm")
    public ApiResult<AccountReconciliation> confirmReconciliation(
            @RequestBody ConfirmReconciliationRequest request,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            
            // 解析日期字符串
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
            Date reconcileDate = sdf.parse(request.getReconcileDate());
            
            AccountReconciliation reconciliation = reconcileService.confirmReconciliation(
                request.getAccountId(),
                reconcileDate,
                request.getEndingBalance(),
                request.getSelectedSplitIds(),
                username
            );
            
            return ApiResult.success(reconciliation);
        } catch (java.text.ParseException e) {
            return ApiResult.error(400, "日期格式错误，请使用 yyyy-MM-dd 格式");
        } catch (Exception e) {
            return ApiResult.error(400, e.getMessage());
        }
    }
    
    @Data
    public static class ConfirmReconciliationRequest {
        private Long accountId;
        private String reconcileDate;
        private BigDecimal endingBalance;
        private List<Long> selectedSplitIds;
    }
}


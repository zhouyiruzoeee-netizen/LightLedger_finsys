package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.common.PageResult;
import com.lightledger.entity.ExpenseClaim;
import com.lightledger.service.ExpenseClaimService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/expense/claims")
@RequiredArgsConstructor
public class ExpenseClaimsController {

    private final ExpenseClaimService expenseClaimService;

    @GetMapping
    public ApiResult<PageResult<ExpenseClaim>> getClaimList(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<ExpenseClaim> result = expenseClaimService.getClaimList(status, page, pageSize);
        return ApiResult.success(result);
    }
    
    @GetMapping("/{id}")
    public ApiResult<ExpenseClaim> getClaimById(@PathVariable Long id) {
        ExpenseClaim claim = expenseClaimService.getClaimById(id);
        return ApiResult.success(claim);
    }
}






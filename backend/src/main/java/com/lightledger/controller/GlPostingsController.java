package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.entity.Transaction;
import com.lightledger.mapper.TransactionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/gl/postings")
@RequiredArgsConstructor
public class GlPostingsController {

    private final TransactionMapper transactionMapper;

    @GetMapping("/pending")
    public ApiResult<List<Transaction>> getPendingTransactions() {
        List<Transaction> list = transactionMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("status", "pending")
                .orderBy("date", false)
        );
        return ApiResult.success(list);
    }

    @GetMapping("/posted")
    public ApiResult<List<Transaction>> getPostedTransactions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        List<Transaction> list = transactionMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("status", "posted")
                .orderBy("updated_at", false)
        );
        return ApiResult.success(list);
    }

    @PostMapping("/batch-post")
    public ApiResult<Void> batchPost(@RequestBody BatchPostRequest request) {
        for (Long id : request.getIds()) {
            Transaction transaction = transactionMapper.selectOneById(id);
            if (transaction != null) {
                transaction.setStatus("posted");
                transactionMapper.update(transaction);
            }
        }
        return ApiResult.success(null);
    }

    @lombok.Data
    public static class BatchPostRequest {
        private List<Long> ids;
    }
}



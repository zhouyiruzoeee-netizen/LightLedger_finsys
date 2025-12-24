package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.dto.request.JournalEntryRequest;
import com.lightledger.entity.Transaction;
import com.lightledger.service.JournalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/gl/journals")
@RequiredArgsConstructor
public class GlJournalsController {

    private final JournalService journalService;

    @PostMapping
    public ApiResult<Transaction> createJournal(@Valid @RequestBody JournalEntryRequest request, Authentication authentication) {
        String username = authentication.getName();
        Transaction transaction = journalService.createJournal(request, username);
        return ApiResult.success(transaction);
    }

    @GetMapping
    public ApiResult<List<Transaction>> getJournalList(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        List<Transaction> list = journalService.getJournalList(status, page, pageSize);
        return ApiResult.success(list);
    }
    
    @GetMapping("/{id}")
    public ApiResult<Transaction> getJournalById(@PathVariable Long id) {
        Transaction transaction = journalService.getJournalById(id);
        return ApiResult.success(transaction);
    }
    
    @PutMapping("/{id}")
    public ApiResult<Transaction> updateJournal(
            @PathVariable Long id,
            @Valid @RequestBody JournalEntryRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        Transaction transaction = journalService.updateJournal(id, request, username);
        return ApiResult.success(transaction);
    }
    
    @PostMapping("/{id}/submit")
    public ApiResult<Transaction> submitJournal(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        Transaction transaction = journalService.submitJournal(id, username);
        return ApiResult.success(transaction);
    }
}




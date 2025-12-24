package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.entity.Account;
import com.lightledger.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/gl/accounts")
@RequiredArgsConstructor
public class GlAccountsController {

    private final AccountService accountService;

    @GetMapping("/tree")
    public ApiResult<List<Account>> getAccountTree() {
        List<Account> tree = accountService.getAccountTree();
        return ApiResult.success(tree);
    }

    @GetMapping("/flat")
    public ApiResult<List<Account>> getFlatAccounts() {
        List<Account> accounts = accountService.getFlatAccounts();
        return ApiResult.success(accounts);
    }

    @PostMapping
    public ApiResult<Account> createAccount(@RequestBody Account account) {
        Account created = accountService.createAccount(account);
        return ApiResult.success(created);
    }

    @PutMapping("/{id}")
    public ApiResult<Account> updateAccount(@PathVariable Long id, @RequestBody Account account) {
        Account updated = accountService.updateAccount(id, account);
        return ApiResult.success(updated);
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ApiResult.success(null);
    }

    @GetMapping("/{id}/transactions")
    public ApiResult<List<com.lightledger.entity.Transaction>> getAccountTransactions(@PathVariable Long id) {
        List<com.lightledger.entity.Transaction> transactions = accountService.getAccountTransactions(id);
        return ApiResult.success(transactions);
    }
}






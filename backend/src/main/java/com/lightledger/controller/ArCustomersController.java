package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.common.PageResult;
import com.lightledger.entity.ArCustomer;
import com.lightledger.service.ArCustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ar/customers")
@RequiredArgsConstructor
public class ArCustomersController {

    private final ArCustomerService arCustomerService;

    @GetMapping
    public ApiResult<PageResult<ArCustomer>> getCustomerList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<ArCustomer> result = arCustomerService.getCustomerList(keyword, status, page, pageSize);
        return ApiResult.success(result);
    }

    @GetMapping("/{id}")
    public ApiResult<ArCustomer> getCustomerById(@PathVariable Long id) {
        ArCustomer customer = arCustomerService.getCustomerById(id);
        return ApiResult.success(customer);
    }

    @PostMapping
    public ApiResult<ArCustomer> createCustomer(@RequestBody ArCustomer customer, Authentication authentication) {
        String username = authentication.getName();
        ArCustomer created = arCustomerService.createCustomer(customer, username);
        return ApiResult.success(created);
    }

    @PutMapping("/{id}")
    public ApiResult<ArCustomer> updateCustomer(
            @PathVariable Long id,
            @RequestBody ArCustomer customer,
            Authentication authentication) {
        String username = authentication.getName();
        ArCustomer updated = arCustomerService.updateCustomer(id, customer, username);
        return ApiResult.success(updated);
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteCustomer(@PathVariable Long id) {
        arCustomerService.deleteCustomer(id);
        return ApiResult.success(null);
    }
}






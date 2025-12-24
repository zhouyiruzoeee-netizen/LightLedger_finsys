package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.common.PageResult;
import com.lightledger.dto.request.BillCreateRequest;
import com.lightledger.dto.request.BillUpdateRequest;
import com.lightledger.entity.Bill;
import com.lightledger.service.BillService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ap/bills")
@RequiredArgsConstructor
public class ApBillsController {

    private final BillService billService;

    @GetMapping
    public ApiResult<PageResult<Bill>> getBillList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Bill> result = billService.getBillList(keyword, status, page, pageSize);
        return ApiResult.success(result);
    }
    
    @GetMapping("/{id}")
    public ApiResult<Bill> getBillById(@PathVariable Long id) {
        Bill bill = billService.getBillById(id);
        return ApiResult.success(bill);
    }
    
    @PostMapping
    public ApiResult<Bill> createBill(@RequestBody BillCreateRequest request, Authentication authentication) {
        String username = authentication.getName();
        
        Bill bill = new Bill();
        bill.setVendorId(request.getVendorId());
        bill.setDueDate(request.getDueDate());
        bill.setBillNo(request.getBillNo());
        bill.setStatus(request.getStatus());
        
        Bill created = billService.createBill(bill, request.getLineItems(), username);
        return ApiResult.success(created);
    }
    
    @PutMapping("/{id}")
    public ApiResult<Bill> updateBill(
            @PathVariable Long id,
            @RequestBody BillUpdateRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        
        Bill bill = new Bill();
        bill.setVendorId(request.getVendorId());
        bill.setDueDate(request.getDueDate());
        
        Bill updated = billService.updateBill(id, bill, request.getLineItems(), username);
        return ApiResult.success(updated);
    }
    
    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteBill(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        billService.deleteBill(id, username);
        return ApiResult.success(null);
    }
    
    @PostMapping("/{id}/submit")
    public ApiResult<Bill> submitBill(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        Bill bill = billService.submitBill(id, username);
        return ApiResult.success(bill);
    }
    
    @PostMapping("/{id}/cancel")
    public ApiResult<Bill> cancelBill(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        Bill bill = billService.cancelBill(id, username);
        return ApiResult.success(bill);
    }
}





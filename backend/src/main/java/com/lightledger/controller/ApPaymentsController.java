package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.common.PageResult;
import com.lightledger.dto.request.PaymentCreateRequest;
import com.lightledger.entity.Bill;
import com.lightledger.entity.Payment;
import com.lightledger.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ap/payments")
@RequiredArgsConstructor
public class ApPaymentsController {

    private final PaymentService paymentService;

    @GetMapping("/pending")
    public ApiResult<List<Bill>> getPendingBills(
            @RequestParam(required = false) Long vendorId,
            @RequestParam(required = false) String status) {
        List<Bill> bills = paymentService.getPendingBills(vendorId, status);
        return ApiResult.success(bills);
    }
    
    @PostMapping
    public ApiResult<Payment> createPayment(@RequestBody PaymentCreateRequest request, Authentication authentication) {
        String username = authentication.getName();
        Payment payment = paymentService.createPayment(request, username);
        return ApiResult.success(payment);
    }
    
    @GetMapping
    public ApiResult<PageResult<Payment>> getPaymentList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Payment> result = paymentService.getPaymentList(page, pageSize);
        return ApiResult.success(result);
    }
}




package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.common.PageResult;
import com.lightledger.entity.Invoice;
import com.lightledger.entity.InvoiceLineItem;
import com.lightledger.service.ArInvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ar/invoices")
@RequiredArgsConstructor
public class ArInvoicesController {

    private final ArInvoiceService arInvoiceService;

    @GetMapping
    public ApiResult<PageResult<Invoice>> getInvoiceList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Invoice> result = arInvoiceService.getInvoiceList(keyword, status, page, pageSize);
        return ApiResult.success(result);
    }
    
    @GetMapping("/{id}")
    public ApiResult<Invoice> getInvoiceById(@PathVariable Long id) {
        Invoice invoice = arInvoiceService.getInvoiceById(id);
        return ApiResult.success(invoice);
    }
    
    @PostMapping
    public ApiResult<Invoice> createInvoice(@RequestBody Invoice invoice, Authentication authentication) {
        String username = authentication.getName();
        List<InvoiceLineItem> lineItems = invoice.getLineItems() != null ? invoice.getLineItems() : List.of();
        Invoice created = arInvoiceService.createInvoice(invoice, lineItems, username);
        return ApiResult.success(created);
    }
    
    @PutMapping("/{id}")
    public ApiResult<Invoice> updateInvoice(
            @PathVariable Long id,
            @RequestBody Invoice invoice,
            Authentication authentication) {
        String username = authentication.getName();
        List<InvoiceLineItem> lineItems = invoice.getLineItems() != null ? invoice.getLineItems() : List.of();
        Invoice updated = arInvoiceService.updateInvoice(id, invoice, lineItems, username);
        return ApiResult.success(updated);
    }
    
    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteInvoice(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        arInvoiceService.deleteInvoice(id, username);
        return ApiResult.success(null);
    }
    
    @PostMapping("/{id}/submit")
    public ApiResult<Invoice> submitInvoice(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        Invoice invoice = arInvoiceService.submitInvoice(id, username);
        return ApiResult.success(invoice);
    }
    
    @PostMapping("/{id}/cancel")
    public ApiResult<Invoice> cancelInvoice(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        Invoice invoice = arInvoiceService.cancelInvoice(id, username);
        return ApiResult.success(invoice);
    }
}


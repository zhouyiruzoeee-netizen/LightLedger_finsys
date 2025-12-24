package com.lightledger.controller;

import com.lightledger.common.ApiResult;
import com.lightledger.common.PageResult;
import com.lightledger.entity.Customer;
import com.lightledger.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/ap/vendors")
@RequiredArgsConstructor
public class ApVendorsController {

    private final CustomerService customerService;

    @GetMapping
    public ApiResult<PageResult<Customer>> getVendorList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.debug("ApVendorsController.getVendorList called - keyword: {}, status: {}, page: {}, pageSize: {}", 
                  keyword, status, page, pageSize);
        PageResult<Customer> result = customerService.getCustomerList(keyword, status, page, pageSize);
        return ApiResult.success(result);
    }

    @GetMapping("/{id}")
    public ApiResult<Customer> getVendorById(@PathVariable Long id) {
        log.debug("ApVendorsController.getVendorById called - id: {}", id);
        Customer vendor = customerService.getCustomerById(id);
        return ApiResult.success(vendor);
    }

    @PostMapping
    public ApiResult<Customer> createVendor(@RequestBody Customer customer, Authentication authentication) {
        log.debug("ApVendorsController.createVendor called - customer: {}, authenticated user: {}", 
                  customer.getName(), authentication != null ? authentication.getName() : "null");
        String username = authentication.getName();
        Customer created = customerService.createCustomer(customer, username);
        return ApiResult.success(created);
    }

    @PutMapping("/{id}")
    public ApiResult<Customer> updateVendor(@PathVariable Long id, @RequestBody Customer customer, Authentication authentication) {
        String username = authentication.getName();
        Customer updated = customerService.updateCustomer(id, customer, username);
        return ApiResult.success(updated);
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteVendor(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ApiResult.success(null);
    }
}




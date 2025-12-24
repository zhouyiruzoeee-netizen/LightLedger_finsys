package com.lightledger.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

@Data
public class PaymentCreateRequest {
    private Long invoiceId;
    private Date paymentDate;
    private String paymentMethod;
    private Long accountId;
    private BigDecimal amount;
}




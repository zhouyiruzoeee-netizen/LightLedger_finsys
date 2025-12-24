package com.lightledger.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Data
public class JournalEntryRequest {
    @NotNull(message = "日期不能为空")
    private Date date;
    
    @NotBlank(message = "参考号不能为空")
    private String reference;
    
    private String description;
    
    @NotBlank(message = "币种不能为空")
    private String currency;
    
    @NotEmpty(message = "分录项不能为空")
    @Valid
    private List<JournalEntryItem> items;
    
    private String status;
    
    @Data
    public static class JournalEntryItem {
        @NotNull(message = "科目ID不能为空")
        private Long accountId;
        
        private String description;
        
        @NotNull(message = "借方金额不能为空")
        private java.math.BigDecimal debit;
        
        @NotNull(message = "贷方金额不能为空")
        private java.math.BigDecimal credit;
        
        private java.math.BigDecimal taxRate;
        
        private String department;
    }
}






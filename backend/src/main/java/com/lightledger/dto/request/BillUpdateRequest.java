package com.lightledger.dto.request;

import com.lightledger.entity.BillLineItem;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class BillUpdateRequest {
    private Long vendorId;
    private Date dueDate;
    private List<BillLineItem> lineItems;
}




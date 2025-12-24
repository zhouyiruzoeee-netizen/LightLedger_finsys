package com.lightledger.service;

import com.lightledger.common.PageResult;
import com.lightledger.common.exception.BusinessException;
import com.lightledger.entity.ExpenseClaim;
import com.lightledger.mapper.ExpenseClaimMapper;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseClaimService {

    private final ExpenseClaimMapper expenseClaimMapper;

    public PageResult<ExpenseClaim> getClaimList(String status, Integer page, Integer pageSize) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderBy("created_at", false);
        
        int offset = (page - 1) * pageSize;
        List<ExpenseClaim> list = expenseClaimMapper.selectListByQuery(queryWrapper.limit(offset, pageSize));
        Long total = expenseClaimMapper.selectCountByQuery(queryWrapper);
        
        return PageResult.of(list, total != null ? total : 0L, page, pageSize);
    }
    
    public ExpenseClaim getClaimById(Long id) {
        ExpenseClaim claim = expenseClaimMapper.selectOneById(id);
        if (claim == null) {
            throw new BusinessException(404, "报销单不存在");
        }
        return claim;
    }
}



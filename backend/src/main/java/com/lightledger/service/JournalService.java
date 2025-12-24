package com.lightledger.service;

import com.lightledger.common.exception.BusinessException;
import com.lightledger.dto.request.JournalEntryRequest;
import com.lightledger.entity.Account;
import com.lightledger.entity.Split;
import com.lightledger.entity.Transaction;
import com.lightledger.mapper.AccountMapper;
import com.lightledger.mapper.SplitMapper;
import com.lightledger.mapper.TransactionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JournalService {

    private final TransactionMapper transactionMapper;
    private final SplitMapper splitMapper;
    private final AccountMapper accountMapper;

    @Transactional
    public Transaction createJournal(JournalEntryRequest request, String username) {
        // 校验借贷平衡
        BigDecimal totalDebit = request.getItems().stream()
            .map(JournalEntryRequest.JournalEntryItem::getDebit)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalCredit = request.getItems().stream()
            .map(JournalEntryRequest.JournalEntryItem::getCredit)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 借贷平衡校验（允许0.01的误差）
        BigDecimal difference = totalDebit.subtract(totalCredit).abs();
        if (difference.compareTo(new BigDecimal("0.01")) > 0) {
            throw new BusinessException(400, "借贷不平衡，借方合计: " + totalDebit + ", 贷方合计: " + totalCredit + ", 差额: " + difference);
        }
        
        if (request.getItems().size() < 2) {
            throw new BusinessException(400, "至少需要2条分录");
        }
        
        // 验证至少有一条借方和一条贷方
        boolean hasDebit = request.getItems().stream().anyMatch(item -> 
            item.getDebit() != null && item.getDebit().compareTo(BigDecimal.ZERO) > 0);
        boolean hasCredit = request.getItems().stream().anyMatch(item -> 
            item.getCredit() != null && item.getCredit().compareTo(BigDecimal.ZERO) > 0);
        
        if (!hasDebit || !hasCredit) {
            throw new BusinessException(400, "至少需要一条借方分录和一条贷方分录");
        }

        // 创建交易主记录
        Transaction transaction = new Transaction();
        transaction.setDate(request.getDate());
        transaction.setReference(request.getReference());
        transaction.setDescription(request.getDescription());
        transaction.setCurrency(request.getCurrency());
        transaction.setStatus(request.getStatus() != null ? request.getStatus() : "draft");
        transaction.setCreatedAt(new java.util.Date());
        transaction.setCreatedBy(username);
        transactionMapper.insert(transaction);

        // 创建分录明细
        for (JournalEntryRequest.JournalEntryItem item : request.getItems()) {
            Split split = new Split();
            split.setTransactionId(transaction.getId());
            split.setAccountId(item.getAccountId());
            split.setDescription(item.getDescription());
            split.setDebit(item.getDebit());
            split.setCredit(item.getCredit());
            split.setAmount(item.getDebit().subtract(item.getCredit()));
            split.setTaxRate(item.getTaxRate() != null ? item.getTaxRate() : BigDecimal.ZERO);
            split.setDepartment(item.getDepartment());
            split.setCreatedAt(new java.util.Date());
            split.setCreatedBy(username);
            
            // 获取科目信息
            Account account = accountMapper.selectOneById(item.getAccountId());
            if (account != null) {
                split.setAccountCode(account.getCode());
                split.setAccountName(account.getName());
            }
            
            splitMapper.insert(split);
        }

        return transaction;
    }

    public List<Transaction> getJournalList(String status, Integer page, Integer pageSize) {
        com.mybatisflex.core.query.QueryWrapper queryWrapper = com.mybatisflex.core.query.QueryWrapper.create();
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderBy("created_at", false);
        
        // 分页
        int offset = (page - 1) * pageSize;
        List<Transaction> transactions = transactionMapper.selectListByQuery(queryWrapper.limit(offset, pageSize));
        
        // 加载分录明细（使用自定义查询方法，排除 account_code 和 account_name）
        for (Transaction transaction : transactions) {
            List<Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
            
            // 填充科目信息
            for (Split split : splits) {
                Account account = accountMapper.selectOneById(split.getAccountId());
                if (account != null) {
                    split.setAccountCode(account.getCode());
                    split.setAccountName(account.getName());
                }
            }
            
            transaction.setItems(splits);
        }
        
        return transactions;
    }
    
    public Transaction getJournalById(Long id) {
        Transaction transaction = transactionMapper.selectOneById(id);
        if (transaction == null) {
            throw new BusinessException(404, "分录不存在");
        }
        
        // 加载分录明细（使用自定义查询方法，排除 account_code 和 account_name）
        List<Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
        
        // 填充科目信息
        for (Split split : splits) {
            Account account = accountMapper.selectOneById(split.getAccountId());
            if (account != null) {
                split.setAccountCode(account.getCode());
                split.setAccountName(account.getName());
            }
        }
        
        transaction.setItems(splits);
        return transaction;
    }
    
    @Transactional
    public Transaction updateJournal(Long id, JournalEntryRequest request, String username) {
        Transaction existing = transactionMapper.selectOneById(id);
        if (existing == null) {
            throw new BusinessException(404, "分录不存在");
        }
        
        // 允许任何状态的分录都可以编辑
        
        // 校验借贷平衡
        BigDecimal totalDebit = request.getItems().stream()
            .map(JournalEntryRequest.JournalEntryItem::getDebit)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalCredit = request.getItems().stream()
            .map(JournalEntryRequest.JournalEntryItem::getCredit)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal difference = totalDebit.subtract(totalCredit).abs();
        if (difference.compareTo(new BigDecimal("0.01")) > 0) {
            throw new BusinessException(400, "借贷不平衡，借方合计: " + totalDebit + ", 贷方合计: " + totalCredit);
        }
        
        // 更新交易主记录
        existing.setDate(request.getDate());
        existing.setReference(request.getReference());
        existing.setDescription(request.getDescription());
        existing.setCurrency(request.getCurrency());
        existing.setUpdatedAt(new java.util.Date());
        existing.setUpdatedBy(username);
        transactionMapper.update(existing);
        
        // 删除旧的分录明细
        splitMapper.deleteByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("transaction_id", id)
        );
        
        // 创建新的分录明细
        for (JournalEntryRequest.JournalEntryItem item : request.getItems()) {
            Split split = new Split();
            split.setTransactionId(existing.getId());
            split.setAccountId(item.getAccountId());
            split.setDescription(item.getDescription());
            split.setDebit(item.getDebit());
            split.setCredit(item.getCredit());
            split.setAmount(item.getDebit().subtract(item.getCredit()));
            split.setTaxRate(item.getTaxRate() != null ? item.getTaxRate() : BigDecimal.ZERO);
            split.setDepartment(item.getDepartment());
            split.setCreatedAt(new java.util.Date());
            split.setCreatedBy(username);
            
            Account account = accountMapper.selectOneById(item.getAccountId());
            if (account != null) {
                split.setAccountCode(account.getCode());
                split.setAccountName(account.getName());
            }
            
            splitMapper.insert(split);
        }
        
        return getJournalById(id);
    }
    
    @Transactional
    public Transaction submitJournal(Long id, String username) {
        Transaction transaction = transactionMapper.selectOneById(id);
        if (transaction == null) {
            throw new BusinessException(404, "分录不存在");
        }
        
        if (!"draft".equals(transaction.getStatus())) {
            throw new BusinessException(400, "只有草稿状态的分录可以提交");
        }
        
        // 再次校验借贷平衡（使用自定义查询方法，排除 account_code 和 account_name）
        List<Split> splits = splitMapper.selectListByTransactionId(id);
        
        BigDecimal totalDebit = splits.stream()
            .map(Split::getDebit)
            .filter(d -> d != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalCredit = splits.stream()
            .map(Split::getCredit)
            .filter(c -> c != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal difference = totalDebit.subtract(totalCredit).abs();
        if (difference.compareTo(new BigDecimal("0.01")) > 0) {
            throw new BusinessException(400, "借贷不平衡，无法提交。借方合计: " + totalDebit + ", 贷方合计: " + totalCredit);
        }
        
        transaction.setStatus("pending");
        transaction.setUpdatedBy(username);
        transactionMapper.update(transaction);
        
        return getJournalById(id);
    }
}

package com.lightledger.service;

import com.lightledger.common.exception.BusinessException;
import com.lightledger.entity.Account;
import com.lightledger.entity.Split;
import com.lightledger.entity.Transaction;
import com.lightledger.mapper.AccountMapper;
import com.lightledger.mapper.SplitMapper;
import com.lightledger.mapper.TransactionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountMapper accountMapper;
    private final SplitMapper splitMapper;
    private final TransactionMapper transactionMapper;

    public List<Account> getAccountTree() {
        List<Account> allAccounts = accountMapper.selectAll();
        
        // 计算每个科目的实时余额（从splits表计算）
        Map<Long, BigDecimal> accountBalances = calculateAccountBalances();
        
        // 更新每个科目的余额
        for (Account account : allAccounts) {
            BigDecimal balance = accountBalances.getOrDefault(account.getId(), BigDecimal.ZERO);
            account.setBalance(balance);
        }
        
        // 计算父科目的余额（子科目余额之和）
        calculateParentBalances(allAccounts, accountBalances);
        
        // 再次更新余额（包含父科目汇总）
        for (Account account : allAccounts) {
            BigDecimal balance = accountBalances.getOrDefault(account.getId(), BigDecimal.ZERO);
            account.setBalance(balance);
        }
        
        return buildTree(allAccounts, null);
    }
    
    /**
     * 计算所有科目的实时余额（从splits表汇总）
     * 根据科目类型和正常余额方向计算，与报表逻辑保持一致
     */
    private Map<Long, BigDecimal> calculateAccountBalances() {
        // 使用借方和贷方分别汇总
        Map<Long, AccountDebitCredit> debitCreditBalances = new HashMap<>();
        
        // 获取所有已过账的交易
        List<Transaction> postedTransactions = transactionMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("status", "posted")
        );
        
        // 汇总借方和贷方
        for (Transaction transaction : postedTransactions) {
            List<Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
            for (Split split : splits) {
                Long accountId = split.getAccountId();
                BigDecimal debit = split.getDebit() != null ? split.getDebit() : BigDecimal.ZERO;
                BigDecimal credit = split.getCredit() != null ? split.getCredit() : BigDecimal.ZERO;
                
                AccountDebitCredit balance = debitCreditBalances.computeIfAbsent(accountId, k -> new AccountDebitCredit());
                balance.debitTotal = balance.debitTotal.add(debit);
                balance.creditTotal = balance.creditTotal.add(credit);
            }
        }
        
        // 根据科目类型和正常余额方向计算余额
        Map<Long, BigDecimal> balances = new HashMap<>();
        List<Account> allAccounts = accountMapper.selectAll();
        
        for (Account account : allAccounts) {
            AccountDebitCredit debitCredit = debitCreditBalances.get(account.getId());
            if (debitCredit == null) {
                balances.put(account.getId(), BigDecimal.ZERO);
                continue;
            }
            
            String type = account.getType();
            BigDecimal balance;
            
            // 按照split分录中的debit和credit计算净余额，不过滤负数
            // 1. 资产类科目（1000）：借方增加，贷方减少，余额 = 借方 - 贷方
            if ("asset".equals(type)) {
                balance = debitCredit.debitTotal.subtract(debitCredit.creditTotal);
            }
            // 2. 负债类科目（2000）：贷方增加，借方减少，余额 = 贷方 - 借方
            else if ("liability".equals(type)) {
                balance = debitCredit.creditTotal.subtract(debitCredit.debitTotal);
            }
            // 3. 所有者权益类（3000）：贷方增加，借方减少，余额 = 贷方 - 借方
            else if ("equity".equals(type)) {
                balance = debitCredit.creditTotal.subtract(debitCredit.debitTotal);
            }
            // 4. 收入类科目（4000）：贷方增加，借方减少，余额 = 贷方 - 借方
            else if ("income".equals(type)) {
                balance = debitCredit.creditTotal.subtract(debitCredit.debitTotal);
            }
            // 5. 费用类科目（5000）：借方增加，贷方减少，余额 = 借方 - 贷方
            else if ("expense".equals(type)) {
                balance = debitCredit.debitTotal.subtract(debitCredit.creditTotal);
            }
            else {
                balance = BigDecimal.ZERO;
            }
            
            balances.put(account.getId(), balance);
        }
        
        return balances;
    }
    
    /**
     * 借方和贷方汇总类
     */
    private static class AccountDebitCredit {
        BigDecimal debitTotal = BigDecimal.ZERO;
        BigDecimal creditTotal = BigDecimal.ZERO;
    }
    
    /**
     * 计算父科目的余额（子科目余额之和）
     * 从叶子节点向上递归汇总
     */
    private void calculateParentBalances(List<Account> allAccounts, Map<Long, BigDecimal> balances) {
        // 按层级从下往上汇总
        // 找到最大层级
        int maxLevel = allAccounts.stream()
            .mapToInt(Account::getLevel)
            .max()
            .orElse(1);
        
        // 从最底层向上逐层汇总
        for (int level = maxLevel; level > 1; level--) {
            for (Account account : allAccounts) {
                if (account.getLevel() == level && account.getParentId() != null) {
                    Long parentId = account.getParentId();
                    BigDecimal childBalance = balances.getOrDefault(account.getId(), BigDecimal.ZERO);
                    BigDecimal parentBalance = balances.getOrDefault(parentId, BigDecimal.ZERO);
                    balances.put(parentId, parentBalance.add(childBalance));
                }
            }
        }
    }

    public List<Account> getFlatAccounts() {
        return accountMapper.selectAll();
    }

    private List<Account> buildTree(List<Account> allAccounts, Long parentId) {
        List<Account> result = new ArrayList<>();
        for (Account account : allAccounts) {
            if ((parentId == null && account.getParentId() == null) ||
                (parentId != null && parentId.equals(account.getParentId()))) {
                account.setChildren(buildTree(allAccounts, account.getId()));
                result.add(account);
            }
        }
        return result;
    }

    @Transactional
    public Account createAccount(Account account) {
        // 检查编码是否已存在
        Account existing = accountMapper.selectOneByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("code", account.getCode())
        );
        if (existing != null) {
            throw new BusinessException("科目编码已存在");
        }
        
        // 设置level（如果有父科目，level = 父科目level + 1，否则为1）
        if (account.getParentId() != null) {
            Account parent = accountMapper.selectOneById(account.getParentId());
            if (parent != null) {
                account.setLevel(parent.getLevel() != null ? parent.getLevel() + 1 : 2);
            } else {
                account.setLevel(2); // 默认二级科目
            }
        } else {
            account.setLevel(1); // 一级科目
        }
        
        // 设置默认值
        if (account.getStatus() == null || account.getStatus().isEmpty()) {
            account.setStatus("active");
        }
        if (account.getCurrency() == null || account.getCurrency().isEmpty()) {
            account.setCurrency("CNY");
        }
        if (account.getCreatedAt() == null) {
            account.setCreatedAt(new java.util.Date());
        }
        
        accountMapper.insert(account);
        return account;
    }

    @Transactional
    public Account updateAccount(Long id, Account account) {
        Account existing = accountMapper.selectOneById(id);
        if (existing == null) {
            throw new BusinessException(404, "科目不存在");
        }
        account.setId(id);
        accountMapper.update(account);
        return account;
    }

    @Transactional
    public void deleteAccount(Long id) {
        // 检查是否被引用
        Long count = splitMapper.selectCountByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("account_id", id)
        );
        if (count != null && count > 0) {
            throw new BusinessException("科目已被引用，无法删除");
        }
        
        // 检查是否有子科目
        Long childCount = accountMapper.selectCountByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("parent_id", id)
        );
        if (childCount != null && childCount > 0) {
            throw new BusinessException("科目存在子科目，无法删除");
        }
        
        accountMapper.deleteById(id);
    }

    public List<Transaction> getAccountTransactions(Long accountId) {
        System.out.println("\n=== getAccountTransactions 开始 ===");
        System.out.println("查询科目ID: " + accountId);
        
        // 查找所有包含该科目的分录（使用自定义查询方法，排除 account_code 和 account_name）
        List<Split> splits = splitMapper.selectListByAccountId(accountId);
        System.out.println("该科目的分录数量: " + splits.size());
        
        // 获取所有相关的交易ID
        Set<Long> transactionIds = splits.stream()
            .map(Split::getTransactionId)
            .collect(Collectors.toSet());
        
        System.out.println("涉及的交易ID: " + transactionIds);
        
        if (transactionIds.isEmpty()) {
            System.out.println("没有找到相关交易");
            return new ArrayList<>();
        }
        
        // 查询所有交易
        List<Transaction> transactions = transactionMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .in("id", new ArrayList<>(transactionIds))
                .orderBy("date", false)
                .orderBy("created_at", false)
        );
        
        System.out.println("查询到的交易数量: " + transactions.size());
        
        // 加载每个交易的分录明细（使用自定义查询方法，排除 account_code 和 account_name）
        for (Transaction transaction : transactions) {
            System.out.println("\n处理交易: " + transaction.getReference() + " (ID:" + transaction.getId() + ")");
            
            List<Split> transactionSplits = splitMapper.selectListByTransactionId(transaction.getId());
            System.out.println("  该交易的分录数量: " + transactionSplits.size());
            
            // 填充科目信息
            for (Split split : transactionSplits) {
                Account account = accountMapper.selectOneById(split.getAccountId());
                if (account != null) {
                    split.setAccountCode(account.getCode());
                    split.setAccountName(account.getName());
                    System.out.println("  分录: " + account.getCode() + " " + account.getName() + 
                                     " | 借:" + split.getDebit() + " | 贷:" + split.getCredit());
                }
            }
            
            transaction.setItems(transactionSplits);
        }
        
        System.out.println("=== getAccountTransactions 结束 ===\n");
        return transactions;
    }
}




package com.lightledger.service;

import com.lightledger.dto.response.DashboardStatsResponse;
import com.lightledger.dto.response.MonthlyIncomeExpenseResponse;
import com.lightledger.entity.Account;
import com.lightledger.entity.Invoice;
import com.lightledger.mapper.AccountMapper;
import com.lightledger.mapper.BillMapper;
import com.lightledger.mapper.ExpenseClaimMapper;
import com.lightledger.mapper.InvoiceMapper;
import com.lightledger.mapper.TransactionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final AccountMapper accountMapper;
    private final BillMapper billMapper;
    private final InvoiceMapper invoiceMapper;
    private final TransactionMapper transactionMapper;
    private final ExpenseClaimMapper expenseClaimMapper;
    private final com.lightledger.mapper.SplitMapper splitMapper;

    public DashboardStatsResponse getSummary() {
        // 计算所有科目的实时余额（从splits表计算）
        Map<Long, BigDecimal> accountBalances = calculateAccountBalances();
        
        // 1. 本期收入：从splits表计算收入类科目（type='income'）的余额总和
        BigDecimal revenue = getAccountBalanceSumFromSplits("income", accountBalances);
        
        // 2. 本期成本：从splits表计算费用类科目（type='expense'）的余额总和
        BigDecimal cost = getAccountBalanceSumFromSplits("expense", accountBalances);
        
        // 3. 净利润 = 收入 - 成本
        BigDecimal profit = revenue.subtract(cost);
        
        // 4. 现金余额：银行存款科目（code='100102'）的余额
        BigDecimal cashFlow = getAccountBalanceByCodeFromSplits("100102", accountBalances);
        
        // 5. 应收余额：从invoices表汇总unpaid_amount（status不为'paid'的账单）
        BigDecimal receivable = getReceivableAmount();
        
        // 6. 应付余额：从invoices表汇总unpaid_amount（作为应付账单）
        BigDecimal payable = getPayableAmount();
        
        // 7. 待过账交易数：status='pending'的transactions数量
        Long pendingCount = transactionMapper.selectCountByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("status", "pending")
        );
        
        // 8. 待审批报销数：status='pending'的expense_claims数量
        Long pendingApprovalCount = expenseClaimMapper.selectCountByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("status", "pending")
        );
        
        // 变化率暂时设为0（因为没有历史数据对比）
        // TODO: 后续可以从历史数据计算真实变化率
        Double revenueChange = 0.0;
        Double costChange = 0.0;
        Double profitChange = 0.0;
        Double cashFlowChange = 0.0;

        return new DashboardStatsResponse(
            revenue != null ? revenue : BigDecimal.ZERO,
            revenueChange,
            cost != null ? cost : BigDecimal.ZERO,
            costChange,
            profit != null ? profit : BigDecimal.ZERO,
            profitChange,
            cashFlow != null ? cashFlow : BigDecimal.ZERO,
            cashFlowChange,
            receivable != null ? receivable : BigDecimal.ZERO,
            payable != null ? payable : BigDecimal.ZERO,
            (pendingCount != null ? pendingCount.intValue() : 0) + 
            (pendingApprovalCount != null ? pendingApprovalCount.intValue() : 0)
        );
    }
    
    /**
     * 计算所有科目的实时余额（从splits表汇总）
     */
    private Map<Long, BigDecimal> calculateAccountBalances() {
        Map<Long, BigDecimal> balances = new HashMap<>();
        
        // 获取所有已过账的交易
        List<com.lightledger.entity.Transaction> postedTransactions = transactionMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("status", "posted")
        );
        
        for (com.lightledger.entity.Transaction transaction : postedTransactions) {
            List<com.lightledger.entity.Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
            for (com.lightledger.entity.Split split : splits) {
                Long accountId = split.getAccountId();
                BigDecimal debit = split.getDebit() != null ? split.getDebit() : BigDecimal.ZERO;
                BigDecimal credit = split.getCredit() != null ? split.getCredit() : BigDecimal.ZERO;
                
                // 根据科目类型计算余额变化
                Account account = accountMapper.selectOneById(accountId);
                if (account != null) {
                    String type = account.getType();
                    BigDecimal change;
                    // 资产和费用类：借方增加，贷方减少
                    // 负债、权益和收入类：贷方增加，借方减少
                    if ("asset".equals(type) || "expense".equals(type)) {
                        change = debit.subtract(credit);
                    } else {
                        change = credit.subtract(debit);
                    }
                    
                    balances.put(accountId, balances.getOrDefault(accountId, BigDecimal.ZERO).add(change));
                }
            }
        }
        
        return balances;
    }
    
    /**
     * 从splits表计算指定类型科目的余额总和
     */
    private BigDecimal getAccountBalanceSumFromSplits(String type, Map<Long, BigDecimal> accountBalances) {
        List<Account> accounts = accountMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("type", type)
                .eq("status", "active")
        );
        
        return accounts.stream()
            .map(account -> accountBalances.getOrDefault(account.getId(), BigDecimal.ZERO))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * 从splits表根据科目编码获取余额
     */
    private BigDecimal getAccountBalanceByCodeFromSplits(String code, Map<Long, BigDecimal> accountBalances) {
        Account account = accountMapper.selectOneByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("code", code)
                .eq("status", "active")
        );
        
        return account != null 
            ? accountBalances.getOrDefault(account.getId(), BigDecimal.ZERO)
            : BigDecimal.ZERO;
    }
    
    /**
     * 获取应收余额（从customers关联的invoices计算）
     */
    private BigDecimal getReceivableAmount() {
        // 从invoices表查询所有未收款的发票
        List<Invoice> invoices = invoiceMapper.selectAllWithoutCustomerName();
        
        return invoices.stream()
            .filter(invoice -> !"paid".equals(invoice.getStatus()))
            .map(Invoice::getUnpaidAmount)
            .filter(amount -> amount != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * 获取应付余额（从bills表汇总unpaid_amount）
     */
    private BigDecimal getPayableAmount() {
        // 从bills表查询所有未付款的账单
        List<com.lightledger.entity.Bill> bills = billMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
        );
        
        return bills.stream()
            .filter(bill -> !"paid".equals(bill.getStatus()))
            .map(com.lightledger.entity.Bill::getUnpaidAmount)
            .filter(amount -> amount != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * 获取月度收入与费用趋势数据（最近6个月）
     */
    public List<MonthlyIncomeExpenseResponse> getMonthlyIncomeExpense() {
        // 获取最近6个月的已过账交易
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, -5); // 从6个月前开始
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startDate = calendar.getTime();
        
        List<com.lightledger.entity.Transaction> transactions = transactionMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("status", "posted")
                .ge("date", startDate)
        );
        
        // 按月份分组计算收入和费用
        Map<String, MonthlyData> monthlyDataMap = new LinkedHashMap<>();
        SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy-MM");
        SimpleDateFormat monthLabelFormat = new SimpleDateFormat("M月", Locale.CHINA);
        
        // 初始化最近6个月的数据
        for (int i = 5; i >= 0; i--) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, -i);
            String monthKey = monthFormat.format(cal.getTime());
            String monthLabel = monthLabelFormat.format(cal.getTime());
            monthlyDataMap.put(monthKey, new MonthlyData(monthKey, monthLabel));
        }
        
        // 遍历所有交易，按月份统计收入和费用
        for (com.lightledger.entity.Transaction transaction : transactions) {
            if (transaction.getDate() == null) continue;
            
            String monthKey = monthFormat.format(transaction.getDate());
            MonthlyData data = monthlyDataMap.get(monthKey);
            if (data == null) continue;
            
            // 获取该交易的所有splits
            List<com.lightledger.entity.Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
            
            for (com.lightledger.entity.Split split : splits) {
                Account account = accountMapper.selectOneById(split.getAccountId());
                if (account == null) continue;
                
                BigDecimal debit = split.getDebit() != null ? split.getDebit() : BigDecimal.ZERO;
                BigDecimal credit = split.getCredit() != null ? split.getCredit() : BigDecimal.ZERO;
                
                // 收入类科目：贷方增加
                if ("income".equals(account.getType())) {
                    data.income = data.income.add(credit);
                }
                // 费用类科目：借方增加
                else if ("expense".equals(account.getType())) {
                    data.expense = data.expense.add(debit);
                }
            }
        }
        
        // 转换为响应对象
        return monthlyDataMap.values().stream()
            .map(data -> {
                BigDecimal total = data.income.add(data.expense);
                return new MonthlyIncomeExpenseResponse(
                    data.month,
                    data.monthLabel,
                    data.income,
                    data.expense,
                    total
                );
            })
            .collect(Collectors.toList());
    }
    
    /**
     * 月度数据内部类
     */
    private static class MonthlyData {
        String month;
        String monthLabel;
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        
        MonthlyData(String month, String monthLabel) {
            this.month = month;
            this.monthLabel = monthLabel;
        }
    }
}


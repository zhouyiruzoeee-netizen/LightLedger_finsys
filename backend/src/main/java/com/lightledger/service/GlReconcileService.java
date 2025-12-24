package com.lightledger.service;

import com.lightledger.common.exception.BusinessException;
import com.lightledger.entity.AccountReconciliation;
import com.lightledger.entity.ReconciliationTransaction;
import com.lightledger.entity.Split;
import com.lightledger.entity.Transaction;
import com.lightledger.mapper.AccountMapper;
import com.lightledger.mapper.AccountReconciliationMapper;
import com.lightledger.mapper.ReconciliationTransactionMapper;
import com.lightledger.mapper.SplitMapper;
import com.lightledger.mapper.TransactionMapper;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 帐内对账服务
 */
@Service
@RequiredArgsConstructor
public class GlReconcileService {

    private final TransactionMapper transactionMapper;
    private final SplitMapper splitMapper;
    private final AccountMapper accountMapper;
    private final AccountReconciliationMapper reconciliationMapper;
    private final ReconciliationTransactionMapper reconciliationTransactionMapper;

    /**
     * 获取对账数据（帐内对账）
     * 
     * @param accountId 科目ID
     * @param reconcileDate 对账日期（显示该日期之前的交易）
     * @return 对账数据
     */
    public ReconcileData getReconcileData(Long accountId, Date reconcileDate) {
        if (accountId == null) {
            throw new BusinessException(400, "科目ID不能为空");
        }
        if (reconcileDate == null) {
            throw new BusinessException(400, "对账日期不能为空");
        }
        
        // 获取期初余额（上一次对账的期末余额）
        AccountReconciliation lastReconciliation = reconciliationMapper.selectLastReconciliationByAccountId(accountId);
        BigDecimal beginningBalance = BigDecimal.ZERO;
        if (lastReconciliation != null && lastReconciliation.getEndingBalance() != null) {
            beginningBalance = lastReconciliation.getEndingBalance();
        }
        
        // 查找该科目在指定日期之前的所有交易
        // 先查找包含该科目的所有分录
        List<Split> splits = splitMapper.selectListByAccountId(accountId);
        
        // 获取所有相关的交易ID
        Set<Long> transactionIds = splits.stream()
            .map(Split::getTransactionId)
            .collect(Collectors.toSet());
        
        // 查询指定日期之前的交易
        List<Transaction> transactions = new ArrayList<>();
        if (!transactionIds.isEmpty()) {
            transactions = transactionMapper.selectListByQuery(
                QueryWrapper.create()
                    .in("id", new ArrayList<>(transactionIds))
                    .le("date", reconcileDate)
                    .orderBy("date", false)
                    .orderBy("created_at", false)
            );
        }
        
        // 构建交易明细列表（包含借贷双方的完整信息）
        List<TransactionDetail> transactionDetails = new ArrayList<>();
        for (Transaction transaction : transactions) {
            // 获取该交易的所有分录（包含借贷双方）
            List<Split> transactionSplits = splitMapper.selectListByTransactionId(transaction.getId());
            
            // 填充科目信息
            for (Split split : transactionSplits) {
                com.lightledger.entity.Account account = accountMapper.selectOneById(split.getAccountId());
                if (account != null) {
                    split.setAccountCode(account.getCode());
                    split.setAccountName(account.getName());
                }
            }
            
            // 查找该科目在该交易中的分录
            Split accountSplit = transactionSplits.stream()
                .filter(s -> s.getAccountId().equals(accountId))
                .findFirst()
                .orElse(null);
            
            if (accountSplit != null) {
                // 为每个交易创建一个明细，包含该科目的分录和所有其他科目的分录（借贷双方）
                TransactionDetail detail = new TransactionDetail();
                detail.setId(transaction.getId().toString());
                detail.setSplitId(accountSplit.getId().toString());
                detail.setDate(transaction.getDate());
                detail.setReference(transaction.getReference());
                detail.setDescription(accountSplit.getDescription() != null ? 
                    accountSplit.getDescription() : transaction.getDescription());
                detail.setDebit(accountSplit.getDebit() != null ? accountSplit.getDebit() : BigDecimal.ZERO);
                detail.setCredit(accountSplit.getCredit() != null ? accountSplit.getCredit() : BigDecimal.ZERO);
                detail.setSelected(false);
                
                // 设置该交易的所有分录（借贷双方）
                List<SplitDetail> splitDetails = new ArrayList<>();
                for (Split split : transactionSplits) {
                    SplitDetail sd = new SplitDetail();
                    sd.setId(split.getId().toString());
                    sd.setAccountId(split.getAccountId());
                    sd.setAccountCode(split.getAccountCode());
                    sd.setAccountName(split.getAccountName());
                    sd.setDescription(split.getDescription());
                    sd.setDebit(split.getDebit() != null ? split.getDebit() : BigDecimal.ZERO);
                    sd.setCredit(split.getCredit() != null ? split.getCredit() : BigDecimal.ZERO);
                    sd.setIsSelectedAccount(split.getAccountId().equals(accountId));
                    splitDetails.add(sd);
                }
                detail.setSplits(splitDetails);
                
                // 计算借贷平衡
                BigDecimal totalDebit = transactionSplits.stream()
                    .map(s -> s.getDebit() != null ? s.getDebit() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal totalCredit = transactionSplits.stream()
                    .map(s -> s.getCredit() != null ? s.getCredit() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                detail.setIsBalanced(totalDebit.compareTo(totalCredit) == 0);
                detail.setTotalDebit(totalDebit);
                detail.setTotalCredit(totalCredit);
                
                transactionDetails.add(detail);
            }
        }
        
        ReconcileData data = new ReconcileData();
        data.setAccountId(accountId);
        data.setReconcileDate(reconcileDate);
        data.setBeginningBalance(beginningBalance);
        data.setTransactionDetails(transactionDetails);
        
        return data;
    }
    
    /**
     * 确认对账
     * 
     * @param accountId 科目ID
     * @param reconcileDate 对账日期
     * @param endingBalance 期末余额
     * @param selectedSplitIds 选中的分录ID列表
     * @param username 用户名
     * @return 对账记录
     */
    @Transactional
    public AccountReconciliation confirmReconciliation(
            Long accountId, 
            Date reconcileDate, 
            BigDecimal endingBalance,
            List<Long> selectedSplitIds,
            String username) {
        
        if (accountId == null) {
            throw new BusinessException(400, "科目ID不能为空");
        }
        if (reconcileDate == null) {
            throw new BusinessException(400, "对账日期不能为空");
        }
        if (endingBalance == null) {
            throw new BusinessException(400, "期末余额不能为空");
        }
        
        // 获取对账数据
        ReconcileData data = getReconcileData(accountId, reconcileDate);
        
        // 计算已选交易发生额
        BigDecimal selectedAmount = BigDecimal.ZERO;
        if (selectedSplitIds != null && !selectedSplitIds.isEmpty()) {
            for (TransactionDetail detail : data.getTransactionDetails()) {
                if (selectedSplitIds.contains(Long.parseLong(detail.getSplitId()))) {
                    // 借方增加余额，贷方减少余额
                    selectedAmount = selectedAmount.add(detail.getDebit()).subtract(detail.getCredit());
                }
            }
        }
        
        // 计算余额
        BigDecimal calculatedBalance = data.getBeginningBalance().add(selectedAmount);
        BigDecimal difference = calculatedBalance.subtract(endingBalance);
        
        // 检查差额是否为0
        if (difference.abs().compareTo(new BigDecimal("0.01")) > 0) {
            throw new BusinessException(400, "差额不为0，无法确认对账。差额: " + difference);
        }
        
        // 创建对账记录
        AccountReconciliation reconciliation = new AccountReconciliation();
        reconciliation.setAccountId(accountId);
        reconciliation.setReconcileDate(reconcileDate);
        reconciliation.setBeginningBalance(data.getBeginningBalance());
        reconciliation.setEndingBalance(endingBalance);
        reconciliation.setCalculatedBalance(calculatedBalance);
        reconciliation.setDifference(difference);
        reconciliation.setStatus("confirmed");
        reconciliation.setCreatedAt(new Date());
        reconciliation.setCreatedBy(username);
        
        reconciliationMapper.insert(reconciliation);
        
        // 保存对账交易明细
        if (selectedSplitIds != null && !selectedSplitIds.isEmpty()) {
            for (Long splitId : selectedSplitIds) {
                // 查找对应的交易ID
                Split split = splitMapper.selectOneById(splitId);
                if (split != null) {
                    ReconciliationTransaction rt = new ReconciliationTransaction();
                    rt.setReconciliationId(reconciliation.getId());
                    rt.setTransactionId(split.getTransactionId());
                    rt.setSplitId(splitId);
                    rt.setSelected(true);
                    rt.setCreatedAt(new Date());
                    reconciliationTransactionMapper.insert(rt);
                }
            }
        }
        
        return reconciliation;
    }
    
    // 内部类：分录明细（借贷双方）
    @lombok.Data
    public static class SplitDetail {
        private String id; // 分录ID
        private Long accountId; // 科目ID
        private String accountCode; // 科目编码
        private String accountName; // 科目名称
        private String description; // 描述
        private BigDecimal debit; // 借方
        private BigDecimal credit; // 贷方
        private Boolean isSelectedAccount = false; // 是否为选中的科目
    }
    
    // 内部类：交易明细
    @lombok.Data
    public static class TransactionDetail {
        private String id; // 交易ID
        private String splitId; // 选中科目的分录ID
        private Date date;
        private String reference;
        private String description;
        private BigDecimal debit; // 选中科目的借方
        private BigDecimal credit; // 选中科目的贷方
        private Boolean selected = false;
        private List<SplitDetail> splits = new ArrayList<>(); // 该交易的所有分录（借贷双方）
        private Boolean isBalanced = false; // 是否平衡
        private BigDecimal totalDebit = BigDecimal.ZERO; // 总借方
        private BigDecimal totalCredit = BigDecimal.ZERO; // 总贷方
    }
    
    // 内部类：对账数据
    @lombok.Data
    public static class ReconcileData {
        private Long accountId;
        private Date reconcileDate;
        private BigDecimal beginningBalance = BigDecimal.ZERO;
        private BigDecimal endingBalance;
        private BigDecimal calculatedBalance = BigDecimal.ZERO;
        private BigDecimal difference = BigDecimal.ZERO;
        private List<TransactionDetail> transactionDetails = new ArrayList<>();
    }
}


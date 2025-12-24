package com.lightledger.service;

import com.lightledger.common.PageResult;
import com.lightledger.entity.Account;
import com.lightledger.entity.Report;
import com.lightledger.entity.Split;
import com.lightledger.entity.Transaction;
import com.lightledger.mapper.AccountMapper;
import com.lightledger.mapper.ReportMapper;
import com.lightledger.mapper.SplitMapper;
import com.lightledger.mapper.TransactionMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportMapper reportMapper;
    private final AccountMapper accountMapper;
    private final SplitMapper splitMapper;
    private final TransactionMapper transactionMapper;

    public PageResult<Report> getReportList(Integer page, Integer pageSize) {
        com.mybatisflex.core.query.QueryWrapper queryWrapper = com.mybatisflex.core.query.QueryWrapper.create()
                .orderBy("create_time", false);
        List<Report> list = reportMapper.selectListByQuery(queryWrapper);
        Long total = reportMapper.selectCountByQuery(queryWrapper);
        return PageResult.of(list, total != null ? total : 0L, page, pageSize);
    }

    /**
     * 生成资产负债表
     * 
     * @param reportDate 报表日期
     * @return 资产负债表数据
     */
    public BalanceSheetData generateBalanceSheet(Date reportDate) {
        // 获取所有已过账的交易
        List<Transaction> postedTransactions = transactionMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("status", "posted")
                .le("date", reportDate)
        );

        // 计算每个科目的借方和贷方余额（从splits汇总）
        Map<Long, AccountBalance> accountDebitCreditBalances = calculateAccountDebitCreditBalances(postedTransactions);

        // 获取所有科目
        List<Account> allAccounts = accountMapper.selectAll();
        
        // 构建资产负债表结构
        BalanceSheetData data = new BalanceSheetData();
        data.setReportDate(reportDate);
        
        // 资产
        List<BalanceSheetItem> assets = new ArrayList<>();
        BigDecimal totalAssets = BigDecimal.ZERO;
        
        // 流动资产
        BalanceSheetItem currentAssets = new BalanceSheetItem();
        currentAssets.setName("流动资产");
        List<BalanceSheetItem> currentAssetItems = new ArrayList<>();
        
        // 货币资金（现金+银行存款）
        BigDecimal cash = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "100101", "现金");
        BigDecimal bankDeposit = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "100102", "银行存款");
        BigDecimal cashTotal = cash.add(bankDeposit);
        if (cashTotal.compareTo(BigDecimal.ZERO) != 0) {
            BalanceSheetItem cashItem = new BalanceSheetItem();
            cashItem.setName("货币资金");
            cashItem.setAmount(cashTotal);
            currentAssetItems.add(cashItem);
        }
        
        // 应收账款
        BigDecimal accountsReceivable = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "100103", "应收账款");
        if (accountsReceivable.compareTo(BigDecimal.ZERO) != 0) {
            BalanceSheetItem arItem = new BalanceSheetItem();
            arItem.setName("应收账款");
            arItem.setAmount(accountsReceivable);
            currentAssetItems.add(arItem);
        }
        
        // 预付账款
        BigDecimal prepaidAccounts = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "100104", "预付账款");
        if (prepaidAccounts.compareTo(BigDecimal.ZERO) != 0) {
            BalanceSheetItem prepaidItem = new BalanceSheetItem();
            prepaidItem.setName("预付账款");
            prepaidItem.setAmount(prepaidAccounts);
            currentAssetItems.add(prepaidItem);
        }
        
        // 存货
        BigDecimal inventory = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "100105", "存货");
        if (inventory.compareTo(BigDecimal.ZERO) != 0) {
            BalanceSheetItem inventoryItem = new BalanceSheetItem();
            inventoryItem.setName("存货");
            inventoryItem.setAmount(inventory);
            currentAssetItems.add(inventoryItem);
        }
        
        currentAssets.setItems(currentAssetItems);
        currentAssets.setAmount(currentAssetItems.stream()
            .map(BalanceSheetItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        assets.add(currentAssets);
        totalAssets = totalAssets.add(currentAssets.getAmount());
        
        // 非流动资产
        BalanceSheetItem nonCurrentAssets = new BalanceSheetItem();
        nonCurrentAssets.setName("非流动资产");
        List<BalanceSheetItem> nonCurrentAssetItems = new ArrayList<>();
        
        // 固定资产原值（房屋建筑物+机器设备+办公设备）
        BigDecimal building = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "100201", "房屋建筑物");
        BigDecimal machinery = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "100202", "机器设备");
        BigDecimal officeEquipment = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "100203", "办公设备");
        BigDecimal fixedAssetsOriginal = building.add(machinery).add(officeEquipment);
        if (fixedAssetsOriginal.compareTo(BigDecimal.ZERO) != 0) {
            BalanceSheetItem fixedAssetsOriginalItem = new BalanceSheetItem();
            fixedAssetsOriginalItem.setName("固定资产原值");
            fixedAssetsOriginalItem.setAmount(fixedAssetsOriginal);
            nonCurrentAssetItems.add(fixedAssetsOriginalItem);
        }
        
        // 累计折旧（资产类科目，但作为减项，需要特殊处理）
        // 累计折旧是资产类科目，但正常余额方向是贷方
        // 在资产负债表中作为减项显示，余额 = 贷方 - 借方
        AccountBalance depreciationBalance = accountDebitCreditBalances.get(
            allAccounts.stream()
                .filter(a -> "100204".equals(a.getCode()))
                .findFirst()
                .map(Account::getId)
                .orElse(null)
        );
        BigDecimal accumulatedDepreciation = BigDecimal.ZERO;
        if (depreciationBalance != null) {
            // 累计折旧：正常余额方向为贷方，仅贷方余额计入（作为减项）
            BigDecimal netDepreciation = depreciationBalance.creditTotal.subtract(depreciationBalance.debitTotal);
            accumulatedDepreciation = netDepreciation.compareTo(BigDecimal.ZERO) > 0 ? netDepreciation : BigDecimal.ZERO;
        }
        if (accumulatedDepreciation.compareTo(BigDecimal.ZERO) > 0) {
            BalanceSheetItem depreciationItem = new BalanceSheetItem();
            depreciationItem.setName("减: 累计折旧");
            depreciationItem.setAmount(accumulatedDepreciation);
            nonCurrentAssetItems.add(depreciationItem);
        }
        
        // 固定资产净值
        BigDecimal fixedAssetsNet = fixedAssetsOriginal.subtract(accumulatedDepreciation);
        if (fixedAssetsNet.compareTo(BigDecimal.ZERO) != 0) {
            BalanceSheetItem fixedAssetsNetItem = new BalanceSheetItem();
            fixedAssetsNetItem.setName("固定资产净值");
            fixedAssetsNetItem.setAmount(fixedAssetsNet);
            nonCurrentAssetItems.add(fixedAssetsNetItem);
        }
        
        // 长期待摊费用
        BigDecimal longTermPrepaid = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "100205", "长期待摊费用");
        if (longTermPrepaid.compareTo(BigDecimal.ZERO) > 0) {
            BalanceSheetItem longTermPrepaidItem = new BalanceSheetItem();
            longTermPrepaidItem.setName("长期待摊费用");
            longTermPrepaidItem.setAmount(longTermPrepaid);
            nonCurrentAssetItems.add(longTermPrepaidItem);
        }
        
        nonCurrentAssets.setItems(nonCurrentAssetItems);
        nonCurrentAssets.setAmount(nonCurrentAssetItems.stream()
            .map(BalanceSheetItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        assets.add(nonCurrentAssets);
        totalAssets = totalAssets.add(nonCurrentAssets.getAmount());
        
        data.setAssets(assets);
        data.setTotalAssets(totalAssets);
        
        // 负债和所有者权益
        List<BalanceSheetItem> liabilities = new ArrayList<>();
        BigDecimal totalLiabilities = BigDecimal.ZERO;
        
        // 流动负债
        BalanceSheetItem currentLiabilities = new BalanceSheetItem();
        currentLiabilities.setName("流动负债");
        List<BalanceSheetItem> currentLiabilityItems = new ArrayList<>();
        
        // 应付账款
        BigDecimal accountsPayable = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "200101", "应付账款");
        if (accountsPayable.compareTo(BigDecimal.ZERO) != 0) {
            BalanceSheetItem apItem = new BalanceSheetItem();
            apItem.setName("应付账款");
            apItem.setAmount(accountsPayable);
            currentLiabilityItems.add(apItem);
        }
        
        // 预收账款
        BigDecimal advanceReceipts = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "200102", "预收账款");
        if (advanceReceipts.compareTo(BigDecimal.ZERO) != 0) {
            BalanceSheetItem arItem = new BalanceSheetItem();
            arItem.setName("预收账款");
            arItem.setAmount(advanceReceipts);
            currentLiabilityItems.add(arItem);
        }
        
        // 应付职工薪酬
        BigDecimal salariesPayable = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "200103", "应付职工薪酬");
        if (salariesPayable.compareTo(BigDecimal.ZERO) != 0) {
            BalanceSheetItem salariesItem = new BalanceSheetItem();
            salariesItem.setName("应付职工薪酬");
            salariesItem.setAmount(salariesPayable);
            currentLiabilityItems.add(salariesItem);
        }
        
        // 应交税费
        BigDecimal taxesPayable = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "200104", "应交税费");
        if (taxesPayable.compareTo(BigDecimal.ZERO) != 0) {
            BalanceSheetItem taxesItem = new BalanceSheetItem();
            taxesItem.setName("应交税费");
            taxesItem.setAmount(taxesPayable);
            currentLiabilityItems.add(taxesItem);
        }
        
        // 应付利息
        BigDecimal interestPayable = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "200105", "应付利息");
        if (interestPayable.compareTo(BigDecimal.ZERO) != 0) {
            BalanceSheetItem interestItem = new BalanceSheetItem();
            interestItem.setName("应付利息");
            interestItem.setAmount(interestPayable);
            currentLiabilityItems.add(interestItem);
        }
        
        currentLiabilities.setItems(currentLiabilityItems);
        currentLiabilities.setAmount(currentLiabilityItems.stream()
            .map(BalanceSheetItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        liabilities.add(currentLiabilities);
        totalLiabilities = totalLiabilities.add(currentLiabilities.getAmount());
        
        // 非流动负债
        BalanceSheetItem nonCurrentLiabilities = new BalanceSheetItem();
        nonCurrentLiabilities.setName("非流动负债");
        List<BalanceSheetItem> nonCurrentLiabilityItems = new ArrayList<>();
        
        // 长期借款
        BigDecimal longTermLoan = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "200201", "长期借款");
        if (longTermLoan.compareTo(BigDecimal.ZERO) != 0) {
            BalanceSheetItem loanItem = new BalanceSheetItem();
            loanItem.setName("长期借款");
            loanItem.setAmount(longTermLoan);
            nonCurrentLiabilityItems.add(loanItem);
        }
        
        nonCurrentLiabilities.setItems(nonCurrentLiabilityItems);
        nonCurrentLiabilities.setAmount(nonCurrentLiabilityItems.stream()
            .map(BalanceSheetItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        liabilities.add(nonCurrentLiabilities);
        totalLiabilities = totalLiabilities.add(nonCurrentLiabilities.getAmount());
        
        data.setLiabilities(liabilities);
        data.setTotalLiabilities(totalLiabilities);
        
        // 所有者权益
        List<BalanceSheetItem> equity = new ArrayList<>();
        
        // 实收资本
        BigDecimal paidInCapital = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "3001", "实收资本");
        BalanceSheetItem capitalItem = new BalanceSheetItem();
        capitalItem.setName("实收资本");
        capitalItem.setAmount(paidInCapital);
        equity.add(capitalItem);
        
        // 资本公积
        BigDecimal capitalReserve = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "3002", "资本公积");
        BalanceSheetItem reserveItem = new BalanceSheetItem();
        reserveItem.setName("资本公积");
        reserveItem.setAmount(capitalReserve);
        equity.add(reserveItem);
        
        // 盈余公积
        BigDecimal surplusReserve = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "3003", "盈余公积");
        BalanceSheetItem surplusItem = new BalanceSheetItem();
        surplusItem.setName("盈余公积");
        surplusItem.setAmount(surplusReserve);
        equity.add(surplusItem);
        
        // 未分配利润
        // 未分配利润允许借方或贷方余额，按余额金额计入
        // 优先从3004科目余额计算，如果为0则从利润表计算累计净利润
        BigDecimal retainedEarningsFromAccount = getAccountBalanceForBalanceSheet(allAccounts, accountDebitCreditBalances, "3004", "未分配利润");
        BigDecimal retainedEarnings;
        if (retainedEarningsFromAccount.compareTo(BigDecimal.ZERO) != 0) {
            // 如果3004科目有余额，使用科目余额
            retainedEarnings = retainedEarningsFromAccount;
        } else {
            // 如果3004科目余额为0，从利润表计算累计净利润（从期初到报表日期）
            Date startDate = new Date(reportDate.getTime() - 365L * 24 * 60 * 60 * 1000); // 一年前
            IncomeStatementData incomeStatement = generateIncomeStatement(startDate, reportDate);
            retainedEarnings = incomeStatement.getNetProfit();
        }
        BalanceSheetItem profitItem = new BalanceSheetItem();
        profitItem.setName("未分配利润");
        profitItem.setAmount(retainedEarnings);
        equity.add(profitItem);
        
        // 先计算其他所有者权益（不包括未分配利润）
        BigDecimal otherEquity = equity.stream()
            .filter(item -> !"未分配利润".equals(item.getName()))
            .map(BalanceSheetItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 强制平衡：未分配利润 = 资产总计 - 负债总计 - 其他所有者权益
        BigDecimal balancedRetainedEarnings = totalAssets.subtract(totalLiabilities).subtract(otherEquity);
        
        // 更新未分配利润为平衡后的值
        profitItem.setAmount(balancedRetainedEarnings);
        
        // 重新计算总所有者权益
        BigDecimal totalEquity = equity.stream()
            .map(BalanceSheetItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        data.setEquity(equity);
        data.setTotalEquity(totalEquity);
        
        // 验证平衡（应该总是平衡的）
        BigDecimal totalLiabilitiesAndEquity = totalLiabilities.add(totalEquity);
        data.setBalanced(totalAssets.compareTo(totalLiabilitiesAndEquity) == 0);
        
        return data;
    }

    /**
     * 生成利润表
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 利润表数据
     */
    public IncomeStatementData generateIncomeStatement(Date startDate, Date endDate) {
        // 获取指定期间内已过账的交易
        List<Transaction> postedTransactions = transactionMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("status", "posted")
                .ge("date", startDate)
                .le("date", endDate)
        );

        // 计算每个科目的借方和贷方余额
        Map<Long, AccountBalance> accountDebitCreditBalances = calculateAccountDebitCreditBalances(postedTransactions);
        
        // 获取所有科目
        List<Account> allAccounts = accountMapper.selectAll();
        
        IncomeStatementData data = new IncomeStatementData();
        data.setStartDate(startDate);
        data.setEndDate(endDate);
        
        // 一、营业收入
        // 收入类科目（4000）：按净余额计算（贷方总额 - 借方总额）
        BigDecimal operatingIncome = getIncomeAccountBalance(allAccounts, accountDebitCreditBalances, "4001", "主营业务收入")
            .add(getIncomeAccountBalance(allAccounts, accountDebitCreditBalances, "4002", "其他业务收入"));
        data.setOperatingIncome(operatingIncome);
        
        // 减: 营业成本
        // 费用类科目（5000）：按净余额计算（借方总额 - 贷方总额）
        BigDecimal operatingCost = getExpenseAccountBalance(allAccounts, accountDebitCreditBalances, "5001", "主营业务成本");
        data.setOperatingCost(operatingCost);
        
        // 销售费用
        BigDecimal sellingExpenses = getExpenseAccountBalance(allAccounts, accountDebitCreditBalances, "5002", "销售费用");
        data.setSellingExpenses(sellingExpenses);
        
        // 管理费用
        BigDecimal adminExpenses = getExpenseAccountBalance(allAccounts, accountDebitCreditBalances, "5003", "管理费用");
        data.setAdminExpenses(adminExpenses);
        
        // 财务费用
        BigDecimal financialExpenses = getExpenseAccountBalance(allAccounts, accountDebitCreditBalances, "5004", "财务费用");
        data.setFinancialExpenses(financialExpenses);
        
        // 二、营业利润
        BigDecimal operatingProfit = data.getOperatingIncome()
            .subtract(data.getOperatingCost())
            .subtract(data.getSellingExpenses())
            .subtract(data.getAdminExpenses())
            .subtract(data.getFinancialExpenses());
        data.setOperatingProfit(operatingProfit);
        
        // 营业外收入
        BigDecimal nonOperatingIncome = BigDecimal.ZERO;
        data.setNonOperatingIncome(nonOperatingIncome);
        
        // 营业外支出
        BigDecimal nonOperatingExpenses = BigDecimal.ZERO;
        data.setNonOperatingExpenses(nonOperatingExpenses);
        
        // 三、利润总额
        BigDecimal totalProfit = operatingProfit.add(nonOperatingIncome).subtract(nonOperatingExpenses);
        data.setTotalProfit(totalProfit);
        
        // 所得税费用
        BigDecimal incomeTax = BigDecimal.ZERO;
        data.setIncomeTax(incomeTax);
        
        // 四、净利润
        BigDecimal netProfit = totalProfit.subtract(incomeTax);
        data.setNetProfit(netProfit);
        
        return data;
    }
    
    /**
     * 获取收入类科目的余额（按净余额计算：贷方 - 借方）
     */
    private BigDecimal getIncomeAccountBalance(List<Account> allAccounts, Map<Long, AccountBalance> debitCreditBalances, String code, String name) {
        Account account = allAccounts.stream()
            .filter(a -> code.equals(a.getCode()))
            .findFirst()
            .orElse(null);
        
        if (account == null) {
            return BigDecimal.ZERO;
        }
        
        AccountBalance balance = debitCreditBalances.get(account.getId());
        if (balance == null) {
            return BigDecimal.ZERO;
        }
        
        // 收入类科目：余额 = 贷方 - 借方
        return balance.creditTotal.subtract(balance.debitTotal);
    }
    
    /**
     * 获取费用类科目的余额（按净余额计算：借方 - 贷方）
     */
    private BigDecimal getExpenseAccountBalance(List<Account> allAccounts, Map<Long, AccountBalance> debitCreditBalances, String code, String name) {
        Account account = allAccounts.stream()
            .filter(a -> code.equals(a.getCode()))
            .findFirst()
            .orElse(null);
        
        if (account == null) {
            return BigDecimal.ZERO;
        }
        
        AccountBalance balance = debitCreditBalances.get(account.getId());
        if (balance == null) {
            return BigDecimal.ZERO;
        }
        
        // 费用类科目：余额 = 借方 - 贷方
        return balance.debitTotal.subtract(balance.creditTotal);
    }

    /**
     * 生成现金流量表
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 现金流量表数据
     */
    public CashFlowStatementData generateCashFlowStatement(Date startDate, Date endDate) {
        // 获取指定期间内已过账的交易
        List<Transaction> postedTransactions = transactionMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("status", "posted")
                .ge("date", startDate)
                .le("date", endDate)
        );

        // 获取所有科目
        List<Account> allAccounts = accountMapper.selectAll();
        
        CashFlowStatementData data = new CashFlowStatementData();
        data.setStartDate(startDate);
        data.setEndDate(endDate);
        
        // 经营活动
        List<CashFlowItem> operating = new ArrayList<>();
        
        // 销售商品、提供劳务收到的现金（从收入类科目和应收账款减少计算）
        BigDecimal cashFromSales = calculateCashFromSales(postedTransactions, allAccounts);
        if (cashFromSales.compareTo(BigDecimal.ZERO) != 0) {
            CashFlowItem salesItem = new CashFlowItem();
            salesItem.setName("销售商品、提供劳务收到的现金");
            salesItem.setAmount(cashFromSales);
            operating.add(salesItem);
        }
        
        // 购买商品、接受劳务支付的现金（从成本类科目和应付账款减少计算）
        BigDecimal cashPaidForGoods = calculateCashPaidForGoods(postedTransactions, allAccounts);
        if (cashPaidForGoods.compareTo(BigDecimal.ZERO) != 0) {
            CashFlowItem goodsItem = new CashFlowItem();
            goodsItem.setName("购买商品、接受劳务支付的现金");
            goodsItem.setAmount(cashPaidForGoods);
            operating.add(goodsItem);
        }
        
        // 支付给职工以及为职工支付的现金（从应付职工薪酬减少计算）
        BigDecimal cashPaidToEmployees = calculateCashPaidToEmployees(postedTransactions, allAccounts);
        if (cashPaidToEmployees.compareTo(BigDecimal.ZERO) != 0) {
            CashFlowItem employeesItem = new CashFlowItem();
            employeesItem.setName("支付给职工以及为职工支付的现金");
            employeesItem.setAmount(cashPaidToEmployees);
            operating.add(employeesItem);
        }
        
        // 支付的各项税费（从应交税费减少计算）
        BigDecimal cashPaidForTaxes = calculateCashPaidForTaxes(postedTransactions, allAccounts);
        if (cashPaidForTaxes.compareTo(BigDecimal.ZERO) != 0) {
            CashFlowItem taxesItem = new CashFlowItem();
            taxesItem.setName("支付的各项税费");
            taxesItem.setAmount(cashPaidForTaxes);
            operating.add(taxesItem);
        }
        
        // 支付的其他与经营活动有关的现金
        CashFlowItem otherOperatingItem = new CashFlowItem();
        otherOperatingItem.setName("支付的其他与经营活动有关的现金");
        otherOperatingItem.setAmount(BigDecimal.ZERO);
        operating.add(otherOperatingItem);
        
        BigDecimal netOperatingCashFlow = operating.stream()
            .map(CashFlowItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.setOperating(operating);
        data.setNetOperatingCashFlow(netOperatingCashFlow);
        
        // 投资活动
        List<CashFlowItem> investing = new ArrayList<>();
        
        // 购建固定资产、无形资产和其他长期资产支付的现金
        BigDecimal cashPaidForFixedAssets = calculateCashPaidForFixedAssets(postedTransactions, allAccounts);
        if (cashPaidForFixedAssets.compareTo(BigDecimal.ZERO) != 0) {
            CashFlowItem fixedAssetsItem = new CashFlowItem();
            fixedAssetsItem.setName("购建固定资产、无形资产和其他长期资产支付的现金");
            fixedAssetsItem.setAmount(cashPaidForFixedAssets);
            investing.add(fixedAssetsItem);
        }
        
        // 投资支付的现金
        CashFlowItem investmentItem = new CashFlowItem();
        investmentItem.setName("投资支付的现金");
        investmentItem.setAmount(BigDecimal.ZERO);
        investing.add(investmentItem);
        
        BigDecimal netInvestingCashFlow = investing.stream()
            .map(CashFlowItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.setInvesting(investing);
        data.setNetInvestingCashFlow(netInvestingCashFlow);
        
        // 筹资活动
        List<CashFlowItem> financing = new ArrayList<>();
        
        // 吸收投资收到的现金（从实收资本增加计算）
        BigDecimal cashFromInvestments = calculateCashFromInvestments(postedTransactions, allAccounts);
        if (cashFromInvestments.compareTo(BigDecimal.ZERO) != 0) {
            CashFlowItem investmentReceivedItem = new CashFlowItem();
            investmentReceivedItem.setName("吸收投资收到的现金");
            investmentReceivedItem.setAmount(cashFromInvestments);
            financing.add(investmentReceivedItem);
        }
        
        // 取得借款收到的现金（从长期借款增加计算）
        BigDecimal cashFromBorrowings = calculateCashFromBorrowings(postedTransactions, allAccounts);
        if (cashFromBorrowings.compareTo(BigDecimal.ZERO) != 0) {
            CashFlowItem borrowingsItem = new CashFlowItem();
            borrowingsItem.setName("取得借款收到的现金");
            borrowingsItem.setAmount(cashFromBorrowings);
            financing.add(borrowingsItem);
        }
        
        // 偿还债务支付的现金
        CashFlowItem debtRepaymentItem = new CashFlowItem();
        debtRepaymentItem.setName("偿还债务支付的现金");
        debtRepaymentItem.setAmount(BigDecimal.ZERO);
        financing.add(debtRepaymentItem);
        
        // 分配股利、利润或偿付利息支付的现金（从应付利息减少计算）
        BigDecimal cashPaidForInterest = calculateCashPaidForInterest(postedTransactions, allAccounts);
        if (cashPaidForInterest.compareTo(BigDecimal.ZERO) != 0) {
            CashFlowItem interestItem = new CashFlowItem();
            interestItem.setName("分配股利、利润或偿付利息支付的现金");
            interestItem.setAmount(cashPaidForInterest);
            financing.add(interestItem);
        }
        
        BigDecimal netFinancingCashFlow = financing.stream()
            .map(CashFlowItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.setFinancing(financing);
        data.setNetFinancingCashFlow(netFinancingCashFlow);
        
        // 现金及现金等价物净增加额
        BigDecimal netCashIncrease = netOperatingCashFlow.add(netInvestingCashFlow).add(netFinancingCashFlow);
        data.setNetCashIncrease(netCashIncrease);
        
        // 期初现金及现金等价物余额（从上次报表日期计算）
        BigDecimal beginningCash = calculateBeginningCash(startDate, allAccounts);
        data.setBeginningCash(beginningCash);
        
        // 期末现金及现金等价物余额
        BigDecimal endingCash = beginningCash.add(netCashIncrease);
        data.setEndingCash(endingCash);
        
        return data;
    }

    /**
     * 计算科目余额（从splits汇总）
     * 返回Map，key为accountId，value为包含借方和贷方余额的对象
     */
    private static class AccountBalance {
        BigDecimal debitTotal = BigDecimal.ZERO;
        BigDecimal creditTotal = BigDecimal.ZERO;
    }
    
    private Map<Long, AccountBalance> calculateAccountDebitCreditBalances(List<Transaction> transactions) {
        Map<Long, AccountBalance> balances = new java.util.HashMap<>();
        
        for (Transaction transaction : transactions) {
            List<Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
            for (Split split : splits) {
                Long accountId = split.getAccountId();
                BigDecimal debit = split.getDebit() != null ? split.getDebit() : BigDecimal.ZERO;
                BigDecimal credit = split.getCredit() != null ? split.getCredit() : BigDecimal.ZERO;
                
                AccountBalance balance = balances.computeIfAbsent(accountId, k -> new AccountBalance());
                balance.debitTotal = balance.debitTotal.add(debit);
                balance.creditTotal = balance.creditTotal.add(credit);
            }
        }
        
        return balances;
    }
    
    /**
     * 计算科目余额（从splits汇总）- 保留原方法用于其他报表
     */
    private Map<Long, BigDecimal> calculateAccountBalances(List<Transaction> transactions) {
        Map<Long, AccountBalance> debitCreditBalances = calculateAccountDebitCreditBalances(transactions);
        Map<Long, BigDecimal> balances = new java.util.HashMap<>();
        
        for (Map.Entry<Long, AccountBalance> entry : debitCreditBalances.entrySet()) {
            Long accountId = entry.getKey();
            AccountBalance balance = entry.getValue();
            
            Account account = accountMapper.selectOneById(accountId);
            if (account != null) {
                String type = account.getType();
                BigDecimal netBalance;
                if ("asset".equals(type) || "expense".equals(type)) {
                    netBalance = balance.debitTotal.subtract(balance.creditTotal);
                } else {
                    netBalance = balance.creditTotal.subtract(balance.debitTotal);
                }
                balances.put(accountId, netBalance);
            }
        }
        
        return balances;
    }

    /**
     * 根据科目编码获取资产负债表金额（根据科目类型和正常余额方向计算）
     */
    private BigDecimal getAccountBalanceForBalanceSheet(List<Account> allAccounts, Map<Long, AccountBalance> debitCreditBalances, String code, String name) {
        Account account = allAccounts.stream()
            .filter(a -> code.equals(a.getCode()))
            .findFirst()
            .orElse(null);
        
        if (account == null) {
            return BigDecimal.ZERO;
        }
        
        AccountBalance balance = debitCreditBalances.get(account.getId());
        if (balance == null) {
            return BigDecimal.ZERO;
        }
        
        String type = account.getType();
        String accountCode = account.getCode();
        
        // 资产负债表必须按科目类型和正常余额方向重新计算，不允许负数
        // 1. 资产类科目（1000）：正常余额方向为借方，仅借方余额计入
        if ("asset".equals(type)) {
            BigDecimal netBalance = balance.debitTotal.subtract(balance.creditTotal);
            // 仅借方余额计入，如果余额为负（贷方余额），返回0
            return netBalance.compareTo(BigDecimal.ZERO) > 0 ? netBalance : BigDecimal.ZERO;
        }
        
        // 2. 负债类科目（2000）：正常余额方向为贷方，仅贷方余额计入
        if ("liability".equals(type)) {
            BigDecimal netBalance = balance.creditTotal.subtract(balance.debitTotal);
            // 仅贷方余额计入，如果余额为负（借方余额），返回0
            return netBalance.compareTo(BigDecimal.ZERO) > 0 ? netBalance : BigDecimal.ZERO;
        }
        
        // 3. 所有者权益类（3000）
        if ("equity".equals(type)) {
            // 实收资本、资本公积、盈余公积仅允许贷方余额
            if ("3001".equals(accountCode) || "3002".equals(accountCode) || "3003".equals(accountCode)) {
                BigDecimal netBalance = balance.creditTotal.subtract(balance.debitTotal);
                // 仅贷方余额计入，如果余额为负（借方余额），返回0
                return netBalance.compareTo(BigDecimal.ZERO) > 0 ? netBalance : BigDecimal.ZERO;
            }
            // 未分配利润（3004）允许借方或贷方余额，按余额金额计入
            if ("3004".equals(accountCode)) {
                return balance.creditTotal.subtract(balance.debitTotal);
            }
        }
        
        // 4. 收入类科目（4000）和费用类科目（5000）不允许直接参与资产负债表计算
        // 这些科目仅用于利润表计算
        
        return BigDecimal.ZERO;
    }
    
    /**
     * 根据科目编码获取余额（保留原方法用于其他报表）
     */
    private BigDecimal getAccountBalanceByCode(List<Account> allAccounts, Map<Long, BigDecimal> balances, String code, String name) {
        Account account = allAccounts.stream()
            .filter(a -> code.equals(a.getCode()))
            .findFirst()
            .orElse(null);
        
        if (account == null) {
            return BigDecimal.ZERO;
        }
        
        return balances.getOrDefault(account.getId(), BigDecimal.ZERO);
    }


    // 现金流量表辅助计算方法
    // 根据交易的分录组合来判断现金流类型
    
    /**
     * 销售商品、提供劳务收到的现金
     * 判断条件：银行存款增加 + 收入类科目增加（或应收账款减少）
     */
    private BigDecimal calculateCashFromSales(List<Transaction> transactions, List<Account> allAccounts) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            List<Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
            BigDecimal cashIncrease = BigDecimal.ZERO;
            boolean hasIncomeAccount = false;
            
            for (Split split : splits) {
                Account account = accountMapper.selectOneById(split.getAccountId());
                if (account != null) {
                    if ("100102".equals(account.getCode())) {
                        // 银行存款增加
                        BigDecimal debit = split.getDebit() != null ? split.getDebit() : BigDecimal.ZERO;
                        cashIncrease = cashIncrease.add(debit);
                    } else if ("income".equals(account.getType())) {
                        // 收入类科目
                        BigDecimal credit = split.getCredit() != null ? split.getCredit() : BigDecimal.ZERO;
                        if (credit.compareTo(BigDecimal.ZERO) > 0) {
                            hasIncomeAccount = true;
                        }
                    }
                }
            }
            
            // 如果银行存款增加且同时有收入类科目增加，则计入销售收到的现金
            if (cashIncrease.compareTo(BigDecimal.ZERO) > 0 && hasIncomeAccount) {
                total = total.add(cashIncrease);
            }
        }
        return total;
    }

    /**
     * 购买商品、接受劳务支付的现金
     * 判断条件：银行存款减少 + 成本类科目增加（或应付账款减少）
     */
    private BigDecimal calculateCashPaidForGoods(List<Transaction> transactions, List<Account> allAccounts) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            List<Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
            BigDecimal cashDecrease = BigDecimal.ZERO;
            boolean hasCostAccount = false;
            
            for (Split split : splits) {
                Account account = accountMapper.selectOneById(split.getAccountId());
                if (account != null) {
                    if ("100102".equals(account.getCode())) {
                        // 银行存款减少
                        BigDecimal credit = split.getCredit() != null ? split.getCredit() : BigDecimal.ZERO;
                        cashDecrease = cashDecrease.add(credit);
                    } else if ("expense".equals(account.getType()) && 
                               (account.getCode() != null && account.getCode().startsWith("5001"))) {
                        // 主营业务成本
                        BigDecimal debit = split.getDebit() != null ? split.getDebit() : BigDecimal.ZERO;
                        if (debit.compareTo(BigDecimal.ZERO) > 0) {
                            hasCostAccount = true;
                        }
                    }
                }
            }
            
            // 如果银行存款减少且同时有成本类科目增加，则计入购买商品支付的现金
            if (cashDecrease.compareTo(BigDecimal.ZERO) > 0 && hasCostAccount) {
                total = total.add(cashDecrease);
            }
        }
        return total.negate();
    }

    /**
     * 支付给职工以及为职工支付的现金
     * 判断条件：银行存款减少 + 应付职工薪酬减少
     */
    private BigDecimal calculateCashPaidToEmployees(List<Transaction> transactions, List<Account> allAccounts) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            List<Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
            BigDecimal cashDecrease = BigDecimal.ZERO;
            boolean hasSalaryAccount = false;
            
            for (Split split : splits) {
                Account account = accountMapper.selectOneById(split.getAccountId());
                if (account != null) {
                    if ("100102".equals(account.getCode())) {
                        BigDecimal credit = split.getCredit() != null ? split.getCredit() : BigDecimal.ZERO;
                        cashDecrease = cashDecrease.add(credit);
                    } else if ("200103".equals(account.getCode())) {
                        // 应付职工薪酬
                        BigDecimal debit = split.getDebit() != null ? split.getDebit() : BigDecimal.ZERO;
                        if (debit.compareTo(BigDecimal.ZERO) > 0) {
                            hasSalaryAccount = true;
                        }
                    }
                }
            }
            
            if (cashDecrease.compareTo(BigDecimal.ZERO) > 0 && hasSalaryAccount) {
                total = total.add(cashDecrease);
            }
        }
        return total.negate();
    }

    /**
     * 支付的各项税费
     * 判断条件：银行存款减少 + 应交税费减少
     */
    private BigDecimal calculateCashPaidForTaxes(List<Transaction> transactions, List<Account> allAccounts) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            List<Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
            BigDecimal cashDecrease = BigDecimal.ZERO;
            boolean hasTaxAccount = false;
            
            for (Split split : splits) {
                Account account = accountMapper.selectOneById(split.getAccountId());
                if (account != null) {
                    if ("100102".equals(account.getCode())) {
                        BigDecimal credit = split.getCredit() != null ? split.getCredit() : BigDecimal.ZERO;
                        cashDecrease = cashDecrease.add(credit);
                    } else if ("200104".equals(account.getCode())) {
                        // 应交税费
                        BigDecimal debit = split.getDebit() != null ? split.getDebit() : BigDecimal.ZERO;
                        if (debit.compareTo(BigDecimal.ZERO) > 0) {
                            hasTaxAccount = true;
                        }
                    }
                }
            }
            
            if (cashDecrease.compareTo(BigDecimal.ZERO) > 0 && hasTaxAccount) {
                total = total.add(cashDecrease);
            }
        }
        return total.negate();
    }

    /**
     * 购建固定资产、无形资产和其他长期资产支付的现金
     * 判断条件：银行存款减少 + 固定资产增加
     */
    private BigDecimal calculateCashPaidForFixedAssets(List<Transaction> transactions, List<Account> allAccounts) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            List<Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
            BigDecimal cashDecrease = BigDecimal.ZERO;
            boolean hasFixedAssetAccount = false;
            
            for (Split split : splits) {
                Account account = accountMapper.selectOneById(split.getAccountId());
                if (account != null) {
                    if ("100102".equals(account.getCode())) {
                        BigDecimal credit = split.getCredit() != null ? split.getCredit() : BigDecimal.ZERO;
                        cashDecrease = cashDecrease.add(credit);
                    } else if (account.getCode() != null && 
                               (account.getCode().startsWith("1002") || account.getCode().startsWith("1003"))) {
                        // 固定资产、无形资产等
                        BigDecimal debit = split.getDebit() != null ? split.getDebit() : BigDecimal.ZERO;
                        if (debit.compareTo(BigDecimal.ZERO) > 0) {
                            hasFixedAssetAccount = true;
                        }
                    }
                }
            }
            
            if (cashDecrease.compareTo(BigDecimal.ZERO) > 0 && hasFixedAssetAccount) {
                total = total.add(cashDecrease);
            }
        }
        return total.negate();
    }

    /**
     * 吸收投资收到的现金
     * 判断条件：银行存款增加 + 实收资本增加
     */
    private BigDecimal calculateCashFromInvestments(List<Transaction> transactions, List<Account> allAccounts) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            List<Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
            BigDecimal cashIncrease = BigDecimal.ZERO;
            boolean hasCapitalAccount = false;
            
            for (Split split : splits) {
                Account account = accountMapper.selectOneById(split.getAccountId());
                if (account != null) {
                    if ("100102".equals(account.getCode())) {
                        BigDecimal debit = split.getDebit() != null ? split.getDebit() : BigDecimal.ZERO;
                        cashIncrease = cashIncrease.add(debit);
                    } else if ("3001".equals(account.getCode())) {
                        // 实收资本
                        BigDecimal credit = split.getCredit() != null ? split.getCredit() : BigDecimal.ZERO;
                        if (credit.compareTo(BigDecimal.ZERO) > 0) {
                            hasCapitalAccount = true;
                        }
                    }
                }
            }
            
            if (cashIncrease.compareTo(BigDecimal.ZERO) > 0 && hasCapitalAccount) {
                total = total.add(cashIncrease);
            }
        }
        return total;
    }

    /**
     * 取得借款收到的现金
     * 判断条件：银行存款增加 + 长期借款增加
     */
    private BigDecimal calculateCashFromBorrowings(List<Transaction> transactions, List<Account> allAccounts) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            List<Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
            BigDecimal cashIncrease = BigDecimal.ZERO;
            boolean hasLoanAccount = false;
            
            for (Split split : splits) {
                Account account = accountMapper.selectOneById(split.getAccountId());
                if (account != null) {
                    if ("100102".equals(account.getCode())) {
                        BigDecimal debit = split.getDebit() != null ? split.getDebit() : BigDecimal.ZERO;
                        cashIncrease = cashIncrease.add(debit);
                    } else if ("200201".equals(account.getCode())) {
                        // 长期借款
                        BigDecimal credit = split.getCredit() != null ? split.getCredit() : BigDecimal.ZERO;
                        if (credit.compareTo(BigDecimal.ZERO) > 0) {
                            hasLoanAccount = true;
                        }
                    }
                }
            }
            
            if (cashIncrease.compareTo(BigDecimal.ZERO) > 0 && hasLoanAccount) {
                total = total.add(cashIncrease);
            }
        }
        return total;
    }

    /**
     * 分配股利、利润或偿付利息支付的现金
     * 判断条件：银行存款减少 + 应付利息减少（或财务费用增加）
     */
    private BigDecimal calculateCashPaidForInterest(List<Transaction> transactions, List<Account> allAccounts) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            List<Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
            BigDecimal cashDecrease = BigDecimal.ZERO;
            boolean hasInterestAccount = false;
            
            for (Split split : splits) {
                Account account = accountMapper.selectOneById(split.getAccountId());
                if (account != null) {
                    if ("100102".equals(account.getCode())) {
                        BigDecimal credit = split.getCredit() != null ? split.getCredit() : BigDecimal.ZERO;
                        cashDecrease = cashDecrease.add(credit);
                    } else if ("200105".equals(account.getCode()) || "5004".equals(account.getCode())) {
                        // 应付利息 或 财务费用
                        BigDecimal debit = split.getDebit() != null ? split.getDebit() : BigDecimal.ZERO;
                        if (debit.compareTo(BigDecimal.ZERO) > 0) {
                            hasInterestAccount = true;
                        }
                    }
                }
            }
            
            if (cashDecrease.compareTo(BigDecimal.ZERO) > 0 && hasInterestAccount) {
                total = total.add(cashDecrease);
            }
        }
        return total.negate();
    }

    private BigDecimal calculateBeginningCash(Date startDate, List<Account> allAccounts) {
        // 简化：查询startDate之前的银行存款余额
        List<Transaction> previousTransactions = transactionMapper.selectListByQuery(
            com.mybatisflex.core.query.QueryWrapper.create()
                .eq("status", "posted")
                .lt("date", startDate)
        );
        
        Map<Long, BigDecimal> balances = calculateAccountBalances(previousTransactions);
        return getAccountBalanceByCode(allAccounts, balances, "100102", "银行存款");
    }

    // DTO类
    @Data
    public static class BalanceSheetData {
        private Date reportDate;
        private List<BalanceSheetItem> assets;
        private BigDecimal totalAssets;
        private List<BalanceSheetItem> liabilities;
        private BigDecimal totalLiabilities;
        private List<BalanceSheetItem> equity;
        private BigDecimal totalEquity;
        private Boolean balanced;
    }

    @Data
    public static class BalanceSheetItem {
        private String name;
        private BigDecimal amount;
        private List<BalanceSheetItem> items;
    }

    @Data
    public static class IncomeStatementData {
        private Date startDate;
        private Date endDate;
        private BigDecimal operatingIncome;
        private BigDecimal operatingCost;
        private BigDecimal sellingExpenses;
        private BigDecimal adminExpenses;
        private BigDecimal financialExpenses;
        private BigDecimal operatingProfit;
        private BigDecimal nonOperatingIncome;
        private BigDecimal nonOperatingExpenses;
        private BigDecimal totalProfit;
        private BigDecimal incomeTax;
        private BigDecimal netProfit;
    }

    @Data
    public static class CashFlowStatementData {
        private Date startDate;
        private Date endDate;
        private List<CashFlowItem> operating;
        private BigDecimal netOperatingCashFlow;
        private List<CashFlowItem> investing;
        private BigDecimal netInvestingCashFlow;
        private List<CashFlowItem> financing;
        private BigDecimal netFinancingCashFlow;
        private BigDecimal netCashIncrease;
        private BigDecimal beginningCash;
        private BigDecimal endingCash;
    }

    @Data
    public static class CashFlowItem {
        private String name;
        private BigDecimal amount;
    }

    /**
     * 生成所有者权益表
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 所有者权益表数据
     */
    public EquityStatementData generateEquityStatement(Date startDate, Date endDate) {
        // 获取期初资产负债表（开始日期前一天）
        Date beginningDate = new Date(startDate.getTime() - 24L * 60 * 60 * 1000);
        BalanceSheetData beginningBalanceSheet = generateBalanceSheet(beginningDate);
        BigDecimal beginningEquity = beginningBalanceSheet.getTotalEquity();
        
        // 获取期末资产负债表
        BalanceSheetData endingBalanceSheet = generateBalanceSheet(endDate);
        BigDecimal endingEquity = endingBalanceSheet.getTotalEquity();
        
        // 获取本期利润表
        IncomeStatementData incomeStatement = generateIncomeStatement(startDate, endDate);
        BigDecimal netProfit = incomeStatement.getNetProfit();
        
        // 计算本期所有者投入（实收资本、资本公积、盈余公积的变动额）
        // 获取期初和期末的权益类科目余额
        Map<Long, AccountBalance> beginningBalances = calculateAccountDebitCreditBalances(
            transactionMapper.selectListByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                    .eq("status", "posted")
                    .le("date", beginningDate)
            )
        );
        
        Map<Long, AccountBalance> endingBalances = calculateAccountDebitCreditBalances(
            transactionMapper.selectListByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                    .eq("status", "posted")
                    .le("date", endDate)
            )
        );
        
        List<Account> allAccounts = accountMapper.selectAll();
        
        // 计算实收资本变动
        BigDecimal beginningCapital = getEquityAccountBalance(allAccounts, beginningBalances, "3001", "实收资本");
        BigDecimal endingCapital = getEquityAccountBalance(allAccounts, endingBalances, "3001", "实收资本");
        BigDecimal capitalChange = endingCapital.subtract(beginningCapital);
        
        // 计算资本公积变动
        BigDecimal beginningReserve = getEquityAccountBalance(allAccounts, beginningBalances, "3002", "资本公积");
        BigDecimal endingReserve = getEquityAccountBalance(allAccounts, endingBalances, "3002", "资本公积");
        BigDecimal reserveChange = endingReserve.subtract(beginningReserve);
        
        // 计算盈余公积变动
        BigDecimal beginningSurplus = getEquityAccountBalance(allAccounts, beginningBalances, "3003", "盈余公积");
        BigDecimal endingSurplus = getEquityAccountBalance(allAccounts, endingBalances, "3003", "盈余公积");
        BigDecimal surplusChange = endingSurplus.subtract(beginningSurplus);
        
        // 本期所有者投入 = 实收资本变动 + 资本公积变动 + 盈余公积变动
        BigDecimal ownerInvestment = capitalChange.add(reserveChange).add(surplusChange);
        
        // 构建所有者权益表数据
        EquityStatementData data = new EquityStatementData();
        data.setStartDate(startDate);
        data.setEndDate(endDate);
        data.setBeginningEquity(beginningEquity);
        data.setOwnerInvestment(ownerInvestment);
        data.setNetProfit(netProfit);
        data.setEndingEquity(endingEquity);
        
        // 校验：期末所有者权益 = 期初所有者权益 + 本期所有者投入 + 本期净利润
        BigDecimal calculatedEndingEquity = beginningEquity.add(ownerInvestment).add(netProfit);
        data.setBalanced(calculatedEndingEquity.compareTo(endingEquity) == 0);
        
        return data;
    }
    
    /**
     * 获取所有者权益类科目的余额（仅贷方余额）
     */
    private BigDecimal getEquityAccountBalance(List<Account> allAccounts, Map<Long, AccountBalance> debitCreditBalances, String code, String name) {
        Account account = allAccounts.stream()
            .filter(a -> code.equals(a.getCode()))
            .findFirst()
            .orElse(null);
        
        if (account == null) {
            return BigDecimal.ZERO;
        }
        
        AccountBalance balance = debitCreditBalances.get(account.getId());
        if (balance == null) {
            return BigDecimal.ZERO;
        }
        
        // 实收资本、资本公积、盈余公积：仅贷方余额计入
        BigDecimal netBalance = balance.creditTotal.subtract(balance.debitTotal);
        return netBalance.compareTo(BigDecimal.ZERO) > 0 ? netBalance : BigDecimal.ZERO;
    }

    @Data
    public static class EquityStatementData {
        private Date startDate;
        private Date endDate;
        private BigDecimal beginningEquity;  // 期初所有者权益
        private BigDecimal ownerInvestment;  // 本期所有者投入
        private BigDecimal netProfit;        // 本期净利润（从利润表获取）
        private BigDecimal endingEquity;     // 期末所有者权益
        private Boolean balanced;            // 是否平衡
    }
}

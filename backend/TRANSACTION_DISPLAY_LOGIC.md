# 交易在科目树中的显示逻辑

## 核心原则

**一笔交易会同时在所有相关科目的交易记录中显示**

### 示例

假设有一笔交易：
```
日期: 2025-12-24
参考号: JE-2025-1224-001
摘要: 销售商品收款
借方: 银行存款 (100102)  10,000元
贷方: 主营业务收入 (4001)  10,000元
```

这笔交易会在以下科目的交易记录中显示：
1. ✅ **银行存款 (100102)** - 可以看到这笔交易，借方 10,000 元
2. ✅ **主营业务收入 (4001)** - 可以看到这笔交易，贷方 10,000 元
3. ✅ **流动资产 (1001)** - 父科目，汇总子科目余额
4. ✅ **资产 (1000)** - 父科目，汇总子科目余额
5. ✅ **收入 (4000)** - 父科目，汇总子科目余额

---

## 后端实现逻辑

### 1. AccountService.getAccountTransactions(accountId)

```java
public List<Transaction> getAccountTransactions(Long accountId) {
    // 步骤1: 查找所有包含该科目的分录
    List<Split> splits = splitMapper.selectListByAccountId(accountId);
    
    // 步骤2: 获取所有相关的交易ID
    Set<Long> transactionIds = splits.stream()
        .map(Split::getTransactionId)
        .collect(Collectors.toSet());
    
    // 步骤3: 查询所有交易
    List<Transaction> transactions = transactionMapper.selectListByQuery(
        QueryWrapper.create()
            .in("id", new ArrayList<>(transactionIds))
            .orderBy("date", false)
    );
    
    // 步骤4: 加载每个交易的所有分录明细（借贷双方）
    for (Transaction transaction : transactions) {
        List<Split> transactionSplits = splitMapper.selectListByTransactionId(transaction.getId());
        // 填充科目信息
        for (Split split : transactionSplits) {
            Account account = accountMapper.selectOneById(split.getAccountId());
            if (account != null) {
                split.setAccountCode(account.getCode());
                split.setAccountName(account.getName());
            }
        }
        transaction.setItems(transactionSplits);
    }
    
    return transactions;
}
```

### 2. 数据结构

#### splits 表存储
```
| id | transaction_id | account_id | debit  | credit |
|----|----------------|------------|--------|--------|
| 1  | 100            | 31 (银行)   | 10000  | 0      |
| 2  | 100            | 26 (收入)   | 0      | 10000  |
```

#### 查询结果
- 查询银行存款 (id=31) 的交易：
  - 找到 transaction_id = 100
  - 返回这笔交易的所有分录（包括银行和收入两条）
  
- 查询主营业务收入 (id=26) 的交易：
  - 找到 transaction_id = 100
  - 返回这笔交易的所有分录（包括银行和收入两条）

---

## 前端显示逻辑

### 科目树交易记录显示

在科目树中点击"显示详情信息"按钮后：

1. **列表视图**：显示所有涉及该科目的交易
   - 日期
   - 参考号
   - 摘要
   - 借方合计
   - 贷方合计
   - 状态

2. **展开视图**：显示该交易的所有借贷分录
   - 科目编码
   - 科目名称（当前科目高亮显示）
   - 描述
   - 借方金额
   - 贷方金额

### 示例显示

```
┌─ 2025-12-24 | JE-2025-1224-001 | 销售商品收款 ──────┐
│ 借方合计: ¥10,000.00  贷方合计: ¥10,000.00  [已过账] │
└────────────────────────────────────────────────────┘
  [展开]
  ┌────────────────────────────────────────────┐
  │ 100102 - 银行存款 [当前科目]  借方: ¥10,000 │
  │ 4001 - 主营业务收入          贷方: ¥10,000 │
  └────────────────────────────────────────────┘
```

---

## 科目余额计算

### AccountService.calculateAccountBalances()

```java
// 获取所有已过账的交易
List<Transaction> postedTransactions = transactionMapper.selectListByQuery(
    QueryWrapper.create().eq("status", "posted")
);

for (Transaction transaction : postedTransactions) {
    List<Split> splits = splitMapper.selectListByTransactionId(transaction.getId());
    for (Split split : splits) {
        Long accountId = split.getAccountId();
        BigDecimal debit = split.getDebit();
        BigDecimal credit = split.getCredit();
        
        // 根据科目类型计算余额变化
        Account account = accountMapper.selectOneById(accountId);
        if ("asset".equals(type) || "expense".equals(type)) {
            change = debit.subtract(credit);  // 借方增加，贷方减少
        } else {
            change = credit.subtract(debit);  // 贷方增加，借方减少
        }
        
        balances.put(accountId, balances.get(accountId) + change);
    }
}
```

### 余额累计示例

假设有以下交易：

**交易1**：销售收款 10,000 元
- 借：银行存款 10,000
- 贷：主营业务收入 10,000

**交易2**：采购付款 3,250 元
- 借：管理费用 3,250
- 贷：银行存款 3,250

**银行存款余额计算**：
```
初始余额: 0
交易1 (借方): 0 + 10,000 = 10,000
交易2 (贷方): 10,000 - 3,250 = 6,750
最终余额: 6,750 元
```

**主营业务收入余额计算**：
```
初始余额: 0
交易1 (贷方): 0 + 10,000 = 10,000
最终余额: 10,000 元
```

**管理费用余额计算**：
```
初始余额: 0
交易2 (借方): 0 + 3,250 = 3,250
最终余额: 3,250 元
```

---

## 验证方法

### 1. 查看科目交易记录
- 进入"会计科目"页面
- 点击任意科目（如"银行存款"）
- 点击"显示详情信息"按钮
- 应该看到所有涉及该科目的交易

### 2. 展开查看借贷双方
- 点击交易列表中的展开按钮
- 应该看到该交易的所有分录
- 当前科目会高亮显示
- 可以看到对方科目信息

### 3. 验证余额
- 科目树右侧显示的余额
- 应该等于所有已过账交易中该科目的借贷累计

---

## 注意事项

1. **只有已过账的交易才计入余额**：`status='posted'`
2. **草稿和待过账交易也会显示**：在交易记录列表中，但不计入余额
3. **借贷必须平衡**：每笔交易的总借方 = 总贷方
4. **双向可见**：借方和贷方的所有科目都能看到该交易


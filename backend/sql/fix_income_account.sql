-- ============================================
-- 快速修复：创建测试收入交易
-- ============================================

-- 1. 检查主营业务收入科目
SELECT '步骤1: 检查主营业务收入科目' AS step;
SELECT id, code, name, type FROM accounts WHERE code = '4001';

-- 2. 检查是否有收入交易
SELECT '步骤2: 检查现有收入交易' AS step;
SELECT 
    t.id,
    t.reference,
    t.status,
    s.account_id,
    a.code,
    s.credit
FROM transactions t
JOIN splits s ON s.transaction_id = t.id
JOIN accounts a ON a.id = s.account_id
WHERE a.code = '4001' AND t.status = 'posted';

-- 3. 创建测试收入交易（如果需要）
SELECT '步骤3: 创建测试收入交易' AS step;

-- 插入交易
INSERT INTO transactions (date, reference, description, currency, status, created_at, created_by)
VALUES (CURDATE(), 'INCOME-TEST-001', '测试销售收入', 'CNY', 'posted', NOW(), 'system');

SET @trans_id = LAST_INSERT_ID();

-- 插入借方分录：银行存款
INSERT INTO splits (transaction_id, account_id, description, debit, credit, amount, created_at, created_by)
SELECT 
    @trans_id,
    id,
    '收到客户款项',
    50000.00,
    0.00,
    50000.00,
    NOW(),
    'system'
FROM accounts WHERE code = '100102' LIMIT 1;

-- 插入贷方分录：主营业务收入
INSERT INTO splits (transaction_id, account_id, description, debit, credit, amount, created_at, created_by)
SELECT 
    @trans_id,
    id,
    '销售商品收入',
    0.00,
    50000.00,
    -50000.00,
    NOW(),
    'system'
FROM accounts WHERE code = '4001' LIMIT 1;

-- 4. 验证插入结果
SELECT '步骤4: 验证交易创建' AS step;
SELECT 
    t.id,
    t.reference,
    t.description,
    t.status,
    s.id AS split_id,
    a.code,
    a.name,
    s.debit,
    s.credit
FROM transactions t
JOIN splits s ON s.transaction_id = t.id
JOIN accounts a ON a.id = s.account_id
WHERE t.reference = 'INCOME-TEST-001';

-- 5. 计算主营业务收入余额
SELECT '步骤5: 计算主营业务收入余额' AS step;
SELECT 
    a.code,
    a.name,
    SUM(CASE WHEN t.status = 'posted' THEN s.credit ELSE 0 END) AS total_credit,
    SUM(CASE WHEN t.status = 'posted' THEN s.debit ELSE 0 END) AS total_debit,
    SUM(CASE WHEN t.status = 'posted' THEN s.credit - s.debit ELSE 0 END) AS balance
FROM accounts a
LEFT JOIN splits s ON s.account_id = a.id
LEFT JOIN transactions t ON t.id = s.transaction_id
WHERE a.code = '4001'
GROUP BY a.id;

-- 6. 检查所有已过账交易
SELECT '步骤6: 所有已过账交易' AS step;
SELECT 
    id,
    reference,
    description,
    status,
    date,
    created_at
FROM transactions
WHERE status = 'posted'
ORDER BY created_at DESC
LIMIT 10;

SELECT '完成! 请重启后端服务并刷新前端页面' AS message;


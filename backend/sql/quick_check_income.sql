-- 快速检查主营业务收入的数据

-- 1. 检查主营业务收入科目
SELECT '1. 主营业务收入科目信息' AS step;
SELECT id, code, name, type, status FROM accounts WHERE code = '4001';

-- 2. 检查所有已过账的交易
SELECT '2. 所有已过账交易' AS step;
SELECT id, reference, description, status, date, created_at 
FROM transactions 
WHERE status = 'posted'
ORDER BY created_at DESC;

-- 3. 检查所有分录（包括科目信息）
SELECT '3. 所有分录详情' AS step;
SELECT 
    s.id AS split_id,
    s.transaction_id,
    t.reference,
    t.status AS trans_status,
    s.account_id,
    a.code AS account_code,
    a.name AS account_name,
    s.debit,
    s.credit,
    s.description
FROM splits s
LEFT JOIN transactions t ON t.id = s.transaction_id
LEFT JOIN accounts a ON a.id = s.account_id
ORDER BY s.transaction_id DESC, s.id;

-- 4. 检查主营业务收入的分录
SELECT '4. 主营业务收入的所有分录' AS step;
SELECT 
    s.id AS split_id,
    s.transaction_id,
    t.reference,
    t.status,
    s.debit,
    s.credit,
    s.amount,
    s.created_at
FROM splits s
LEFT JOIN transactions t ON t.id = s.transaction_id
WHERE s.account_id = (SELECT id FROM accounts WHERE code = '4001')
ORDER BY s.created_at DESC;

-- 5. 计算主营业务收入的余额
SELECT '5. 主营业务收入余额计算（仅已过账交易）' AS step;
SELECT 
    a.code,
    a.name,
    a.type,
    COUNT(s.id) AS split_count,
    SUM(CASE WHEN t.status = 'posted' THEN s.debit ELSE 0 END) AS posted_debit,
    SUM(CASE WHEN t.status = 'posted' THEN s.credit ELSE 0 END) AS posted_credit,
    SUM(CASE WHEN t.status = 'posted' THEN s.credit - s.debit ELSE 0 END) AS calculated_balance
FROM accounts a
LEFT JOIN splits s ON s.account_id = a.id
LEFT JOIN transactions t ON t.id = s.transaction_id
WHERE a.code = '4001'
GROUP BY a.id;

-- 6. 检查收入类科目的所有分录
SELECT '6. 所有收入类科目的分录' AS step;
SELECT 
    a.code,
    a.name,
    s.transaction_id,
    t.reference,
    t.status,
    s.debit,
    s.credit
FROM accounts a
LEFT JOIN splits s ON s.account_id = a.id
LEFT JOIN transactions t ON t.id = s.transaction_id
WHERE a.type = 'income'
ORDER BY a.code, s.transaction_id;


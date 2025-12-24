-- ============================================
-- 修复重复的主营业务收入科目
-- ============================================

-- 1. 查看所有"主营业务收入"科目
SELECT '步骤1: 查看所有主营业务收入科目' AS step;
SELECT 
    id,
    code,
    name,
    type,
    parent_id,
    status,
    created_at
FROM accounts 
WHERE name LIKE '%主营业务收入%'
ORDER BY id;

-- 2. 查看哪个科目有交易数据
SELECT '步骤2: 各科目的交易数据统计' AS step;
SELECT 
    a.id AS account_id,
    a.code,
    a.name,
    COUNT(s.id) AS split_count,
    SUM(s.credit) AS total_credit,
    SUM(s.debit) AS total_debit
FROM accounts a
LEFT JOIN splits s ON s.account_id = a.id
WHERE a.name LIKE '%主营业务收入%'
GROUP BY a.id
ORDER BY a.id;

-- 3. 查看错误科目的详细信息
SELECT '步骤3: 错误科目详细信息' AS step;
SELECT * FROM accounts WHERE code = '400001';

-- 4. 检查错误科目是否有子科目
SELECT '步骤4: 检查是否有子科目' AS step;
SELECT 
    id,
    code,
    name,
    parent_id
FROM accounts 
WHERE parent_id = (SELECT id FROM accounts WHERE code = '400001');

-- 5. 删除错误的科目 (code='400001')
SELECT '步骤5: 删除错误科目 400001' AS step;
DELETE FROM accounts WHERE code = '400001' AND id = 67;

-- 6. 验证删除结果
SELECT '步骤6: 验证删除结果' AS step;
SELECT 
    id,
    code,
    name,
    type
FROM accounts 
WHERE name LIKE '%主营业务收入%'
ORDER BY id;

-- 7. 确认正确的科目信息
SELECT '步骤7: 正确的主营业务收入科目' AS step;
SELECT 
    a.id,
    a.code,
    a.name,
    COUNT(s.id) AS split_count,
    SUM(CASE WHEN t.status='posted' THEN s.credit ELSE 0 END) AS posted_credit
FROM accounts a
LEFT JOIN splits s ON s.account_id = a.id
LEFT JOIN transactions t ON t.id = s.transaction_id
WHERE a.code = '4001'
GROUP BY a.id;

SELECT '完成! 请刷新前端页面，现在应该能正常显示了' AS message;


-- ============================================
-- 修复科目表的所有问题
-- 1. 删除重复科目（如果有交易则合并）
-- 2. 修正错误的 parent_id
-- 3. 删除错误的科目
-- ============================================

-- 步骤1: 查看所有问题科目
SELECT '=== 问题科目列表 ===' AS step;
SELECT 
    a.id,
    a.code,
    a.name,
    a.parent_id,
    p.code AS parent_code,
    COUNT(s.id) AS split_count
FROM accounts a
LEFT JOIN accounts p ON p.id = a.parent_id
LEFT JOIN splits s ON s.account_id = a.id
WHERE a.code IN ('400001', '500001')
   OR a.name IN (SELECT name FROM accounts GROUP BY name HAVING COUNT(*) > 1)
GROUP BY a.id
ORDER BY a.code;

-- 步骤2: 处理 400001 主营业务收入（重复，需要删除或合并）
SELECT '=== 处理 400001 主营业务收入 ===' AS step;

-- 2.1 检查 400001 是否有交易
SELECT 
    '400001 的交易数据' AS info,
    COUNT(*) AS split_count
FROM splits 
WHERE account_id = (SELECT id FROM accounts WHERE code = '400001');

-- 2.2 获取科目ID并迁移交易
SET @account_4001_id = (SELECT id FROM accounts WHERE code = '4001' LIMIT 1);
SET @account_400001_id = (SELECT id FROM accounts WHERE code = '400001' LIMIT 1);

UPDATE splits 
SET account_id = @account_4001_id
WHERE account_id = @account_400001_id;

-- 2.3 删除 400001 科目
DELETE FROM accounts WHERE code = '400001';

-- 步骤3: 处理 500001 销售费用（编码错误，应该是 5002）
SELECT '=== 处理 500001 销售费用 ===' AS step;

-- 3.1 检查是否有交易
SET @account_500001_id = (SELECT id FROM accounts WHERE code = '500001' LIMIT 1);

SELECT 
    '500001 的交易数据' AS info,
    COUNT(*) AS split_count
FROM splits 
WHERE account_id = @account_500001_id;

-- 3.2 如果有交易，迁移到 5002 (销售费用)
SET @account_5002_id = (SELECT id FROM accounts WHERE code = '5002' LIMIT 1);

UPDATE splits 
SET account_id = @account_5002_id
WHERE account_id = @account_500001_id;

-- 3.3 删除 500001 科目
DELETE FROM accounts WHERE code = '500001';

-- 步骤4: 修正 parent_id 错误
SELECT '=== 修正 parent_id ===' AS step;

-- 4.1 获取父科目ID
SET @parent_4000_id = (SELECT id FROM accounts WHERE code = '4000' LIMIT 1);
SET @parent_5000_id = (SELECT id FROM accounts WHERE code = '5000' LIMIT 1);
SET @parent_2002_id = (SELECT id FROM accounts WHERE code = '2002' LIMIT 1);
SET @parent_3000_id = (SELECT id FROM accounts WHERE code = '3000' LIMIT 1);

-- 4.2 修正收入类科目的 parent_id
UPDATE accounts 
SET parent_id = @parent_4000_id
WHERE code IN ('4001', '4002');

-- 4.3 修正费用类科目的 parent_id
UPDATE accounts 
SET parent_id = @parent_5000_id
WHERE code IN ('5001', '5002', '5003', '5004');

-- 4.4 修正长期借款的 parent_id
UPDATE accounts 
SET parent_id = @parent_2002_id
WHERE code = '200201';

-- 4.5 修正所有者权益类科目的 parent_id
UPDATE accounts 
SET parent_id = @parent_3000_id
WHERE code IN ('3001', '3002', '3003', '3004');

-- 步骤5: 验证修复结果
SELECT '=== 验证结果：所有科目及其层级关系 ===' AS step;
SELECT 
    a.id,
    a.code,
    a.name,
    a.type,
    a.parent_id,
    p.code AS parent_code,
    p.name AS parent_name,
    a.level,
    COUNT(s.id) AS split_count
FROM accounts a
LEFT JOIN accounts p ON p.id = a.parent_id
LEFT JOIN splits s ON s.account_id = a.id
GROUP BY a.id
ORDER BY a.code;

-- 步骤6: 检查是否还有重复科目
SELECT '=== 检查重复科目 ===' AS step;
SELECT 
    name,
    COUNT(*) AS count,
    GROUP_CONCAT(code) AS codes
FROM accounts
GROUP BY name
HAVING COUNT(*) > 1;

-- 步骤7: 检查孤立科目（parent_id 指向不存在的科目）
SELECT '=== 检查孤立科目 ===' AS step;
SELECT 
    a.id,
    a.code,
    a.name,
    a.parent_id
FROM accounts a
WHERE a.parent_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM accounts p WHERE p.id = a.parent_id);

SELECT '=== 修复完成！请重启后端服务并刷新前端页面 ===' AS message;


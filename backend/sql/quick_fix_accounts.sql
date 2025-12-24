-- 快速修复脚本（分步执行，避免 MySQL 1093 错误）

-- 第1步：获取所有需要的科目ID
SET @account_4001_id = (SELECT id FROM accounts WHERE code = '4001' LIMIT 1);
SET @account_400001_id = (SELECT id FROM accounts WHERE code = '400001' LIMIT 1);
SET @account_5002_id = (SELECT id FROM accounts WHERE code = '5002' LIMIT 1);
SET @account_500001_id = (SELECT id FROM accounts WHERE code = '500001' LIMIT 1);
SET @parent_4000_id = (SELECT id FROM accounts WHERE code = '4000' LIMIT 1);
SET @parent_5000_id = (SELECT id FROM accounts WHERE code = '5000' LIMIT 1);
SET @parent_2002_id = (SELECT id FROM accounts WHERE code = '2002' LIMIT 1);
SET @parent_3000_id = (SELECT id FROM accounts WHERE code = '3000' LIMIT 1);

-- 第2步：迁移 400001 的交易到 4001
UPDATE splits SET account_id = @account_4001_id WHERE account_id = @account_400001_id;

-- 第3步：删除 400001 科目
DELETE FROM accounts WHERE code = '400001';

-- 第4步：迁移 500001 的交易到 5002
UPDATE splits SET account_id = @account_5002_id WHERE account_id = @account_500001_id;

-- 第5步：删除 500001 科目
DELETE FROM accounts WHERE code = '500001';

-- 第6步：修正 parent_id
UPDATE accounts SET parent_id = @parent_4000_id WHERE code IN ('4001', '4002');
UPDATE accounts SET parent_id = @parent_5000_id WHERE code IN ('5001', '5002', '5003', '5004');
UPDATE accounts SET parent_id = @parent_2002_id WHERE code = '200201';
UPDATE accounts SET parent_id = @parent_3000_id WHERE code IN ('3001', '3002', '3003', '3004');

-- 验证结果
SELECT '=== 修复完成，验证结果 ===' AS message;

SELECT 
    a.id,
    a.code,
    a.name,
    a.parent_id,
    p.code AS parent_code,
    p.name AS parent_name
FROM accounts a
LEFT JOIN accounts p ON p.id = a.parent_id
ORDER BY a.code;

SELECT '=== 检查是否还有重复科目 ===' AS message;
SELECT name, COUNT(*) AS count, GROUP_CONCAT(code) AS codes
FROM accounts
GROUP BY name
HAVING COUNT(*) > 1;


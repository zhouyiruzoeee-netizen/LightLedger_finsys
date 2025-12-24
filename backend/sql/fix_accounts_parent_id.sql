-- ============================================
-- 修复 accounts 表的 parent_id 错误
-- ============================================

-- 修复 200201 的 parent_id（应该是 2002 的ID，不是自己的ID）
UPDATE `accounts` 
SET `parent_id` = (SELECT id FROM (SELECT id FROM accounts WHERE code='2002') AS t)
WHERE `code` = '200201' AND `parent_id` = `id`;

-- 修复 3001, 3002, 3003, 3004 的 parent_id（应该是 3000 的ID）
UPDATE `accounts` 
SET `parent_id` = (SELECT id FROM (SELECT id FROM accounts WHERE code='3000') AS t)
WHERE `code` IN ('3001', '3002', '3003', '3004') AND `parent_id` = `id`;

-- 修复 4001, 4002 的 parent_id（应该是 4000 的ID）
UPDATE `accounts` 
SET `parent_id` = (SELECT id FROM (SELECT id FROM accounts WHERE code='4000') AS t)
WHERE `code` IN ('4001', '4002') AND `parent_id` = `id`;

-- 修复 5001, 5002 的 parent_id（应该是 5000 的ID）
UPDATE `accounts` 
SET `parent_id` = (SELECT id FROM (SELECT id FROM accounts WHERE code='5000') AS t)
WHERE `code` IN ('5001', '5002') AND `parent_id` = `id`;

-- 验证修复结果
SELECT 
    a.id,
    a.code,
    a.name,
    a.parent_id,
    p.code AS parent_code,
    p.name AS parent_name,
    CASE 
        WHEN a.parent_id IS NULL THEN '✓ 根节点'
        WHEN a.parent_id = a.id THEN '✗ 错误：指向自己'
        WHEN p.id IS NULL THEN '✗ 错误：父节点不存在'
        WHEN p.code = SUBSTRING(a.code, 1, LENGTH(a.code) - 1) THEN '✓ 正确'
        ELSE '⚠ 检查'
    END AS status
FROM `accounts` a
LEFT JOIN `accounts` p ON p.id = a.parent_id
ORDER BY a.code;


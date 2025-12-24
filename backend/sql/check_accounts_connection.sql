-- ============================================
-- 检查 accounts 表连接和数据
-- ============================================

-- 1. 检查 accounts 表是否存在
SELECT 
    'accounts 表检查' AS check_type,
    COUNT(*) AS total_count
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'accounts';

-- 2. 检查 accounts 表的数据
SELECT 
    'accounts 表数据' AS check_type,
    COUNT(*) AS total_count,
    COUNT(DISTINCT type) AS type_count,
    MIN(level) AS min_level,
    MAX(level) AS max_level
FROM `accounts`;

-- 3. 查看前10条数据
SELECT 
    id,
    code,
    name,
    type,
    parent_id,
    level,
    currency,
    status,
    created_at
FROM `accounts`
ORDER BY code
LIMIT 10;

-- 4. 检查树形结构（查看父子关系）
SELECT 
    a1.id AS parent_id,
    a1.code AS parent_code,
    a1.name AS parent_name,
    a2.id AS child_id,
    a2.code AS child_code,
    a2.name AS child_name
FROM `accounts` a1
LEFT JOIN `accounts` a2 ON a2.parent_id = a1.id
WHERE a1.parent_id IS NULL
ORDER BY a1.code, a2.code
LIMIT 20;

-- 5. 检查是否有孤立节点（parent_id 指向不存在的科目）
SELECT 
    a.id,
    a.code,
    a.name,
    a.parent_id,
    '父科目不存在' AS issue
FROM `accounts` a
WHERE a.parent_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM `accounts` p WHERE p.id = a.parent_id
  );


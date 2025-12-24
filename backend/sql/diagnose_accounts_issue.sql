-- ============================================
-- 诊断会计科目树连接问题
-- ============================================

-- 1. 检查 accounts 表是否存在
SELECT 
    '表存在性检查' AS check_type,
    CASE 
        WHEN COUNT(*) > 0 THEN '✓ accounts 表存在'
        ELSE '✗ accounts 表不存在'
    END AS status
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'accounts';

-- 2. 检查 accounts 表的数据量
SELECT 
    '数据量检查' AS check_type,
    COUNT(*) AS total_count,
    CASE 
        WHEN COUNT(*) = 0 THEN '✗ 表中没有数据，请执行 seed.sql 初始化数据'
        WHEN COUNT(*) < 10 THEN '⚠ 数据量较少，可能不完整'
        ELSE '✓ 数据量正常'
    END AS status
FROM `accounts`;

-- 3. 检查树形结构完整性
SELECT 
    '树形结构检查' AS check_type,
    COUNT(*) AS total_accounts,
    COUNT(DISTINCT parent_id) AS parent_count,
    SUM(CASE WHEN parent_id IS NULL THEN 1 ELSE 0 END) AS root_count,
    SUM(CASE WHEN parent_id IS NOT NULL THEN 1 ELSE 0 END) AS child_count
FROM `accounts`;

-- 4. 检查是否有孤立节点（parent_id 指向不存在的科目）
SELECT 
    '孤立节点检查' AS check_type,
    COUNT(*) AS orphan_count,
    CASE 
        WHEN COUNT(*) = 0 THEN '✓ 没有孤立节点'
        ELSE CONCAT('✗ 发现 ', COUNT(*), ' 个孤立节点')
    END AS status
FROM `accounts` a
WHERE a.parent_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM `accounts` p WHERE p.id = a.parent_id
  );

-- 5. 显示前10条数据（用于验证）
SELECT 
    '示例数据' AS check_type,
    id,
    code,
    name,
    type,
    parent_id,
    level,
    currency,
    status
FROM `accounts`
ORDER BY code
LIMIT 10;

-- 6. 检查字段类型
SELECT 
    '字段类型检查' AS check_type,
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'accounts'
  AND COLUMN_NAME IN ('id', 'code', 'name', 'type', 'parent_id', 'level', 'currency', 'status')
ORDER BY ORDINAL_POSITION;


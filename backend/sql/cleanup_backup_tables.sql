-- ============================================
-- 清理备份表（在确认数据迁移成功后执行）
-- 执行前请再次确认数据已正确迁移！
-- ============================================

-- 步骤1: 验证数据迁移是否成功
-- 检查 bills 表是否有数据（应该包含原来 invoices 表的数据）
SELECT 
    'bills 表数据检查' AS check_type,
    COUNT(*) AS total_count,
    SUM(total_amount) AS total_amount_sum
FROM `bills`;

-- 检查 bill_line_items 表是否有数据
SELECT 
    'bill_line_items 表数据检查' AS check_type,
    COUNT(*) AS total_count,
    SUM(amount) AS total_amount_sum
FROM `bill_line_items`;

-- 检查备份表的数据（用于对比）
SELECT 
    'invoices_backup 表数据检查' AS check_type,
    COUNT(*) AS total_count,
    SUM(total_amount) AS total_amount_sum
FROM `invoices_backup`;

SELECT 
    'invoice_line_items_backup 表数据检查' AS check_type,
    COUNT(*) AS total_count,
    SUM(amount) AS total_amount_sum
FROM `invoice_line_items_backup`;

-- 步骤2: 对比数据（确保数据迁移正确）
-- bills 表的记录数应该等于 invoices_backup 表的记录数
SELECT 
    '数据对比检查' AS check_type,
    (SELECT COUNT(*) FROM `bills`) AS bills_count,
    (SELECT COUNT(*) FROM `invoices_backup`) AS backup_count,
    CASE 
        WHEN (SELECT COUNT(*) FROM `bills`) = (SELECT COUNT(*) FROM `invoices_backup`) 
        THEN '数据一致 ✓' 
        ELSE '数据不一致 ✗' 
    END AS status;

-- 步骤3: 如果数据验证通过，可以删除备份表
-- 注意：请先手动验证上面的查询结果，确认数据迁移成功后再执行删除操作

-- 删除备份表（取消注释以执行）
-- DROP TABLE IF EXISTS `invoices_backup`;
-- DROP TABLE IF EXISTS `invoice_line_items_backup`;

-- ============================================
-- 执行说明：
-- 1. 先运行上面的验证查询，确认数据迁移成功
-- 2. 如果 bills 表的记录数和 invoices_backup 表的记录数一致
-- 3. 如果 bill_line_items 表的记录数和 invoice_line_items_backup 表的记录数一致
-- 4. 如果金额总和也一致
-- 5. 那么可以安全地删除备份表（取消上面的 DROP TABLE 语句的注释）
-- ============================================


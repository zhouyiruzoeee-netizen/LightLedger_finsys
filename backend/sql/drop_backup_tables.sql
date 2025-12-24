-- ============================================
-- 删除备份表（确认数据迁移成功后执行）
-- 警告：执行此脚本将永久删除备份表！
-- 请确保已经验证数据迁移成功！
-- ============================================

-- 删除 invoices 表的备份
DROP TABLE IF EXISTS `invoices_backup`;

-- 删除 invoice_line_items 表的备份
DROP TABLE IF EXISTS `invoice_line_items_backup`;

-- 验证删除结果
SELECT '备份表已删除' AS status;

-- 检查是否还有其他备份表（可选）
SELECT 
    TABLE_NAME AS backup_table_name
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME LIKE '%_backup'
ORDER BY TABLE_NAME;


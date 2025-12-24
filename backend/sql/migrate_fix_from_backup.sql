-- ============================================
-- 从备份表恢复并正确交换 vendors 和 customers
-- 这个脚本会从备份表恢复数据，然后正确交换
-- ============================================

-- 步骤1: 检查备份表是否存在
SELECT 
    'vendors_backup' AS backup_table,
    COUNT(*) AS count
FROM vendors_backup
UNION ALL
SELECT 
    'customers_backup' AS backup_table,
    COUNT(*) AS count
FROM customers_backup;

-- 步骤2: 清空当前表
TRUNCATE TABLE `vendors`;
TRUNCATE TABLE `customers`;

-- 步骤3: 从备份表恢复数据
-- vendors_backup 里应该是原来的 vendors 数据（实际是客户数据）
-- customers_backup 里应该是原来的 customers 数据（实际是供应商数据）

-- 步骤4: 获取最大 ID 并设置偏移量
SET @max_id = GREATEST(
    COALESCE((SELECT MAX(id) FROM vendors_backup), 0),
    COALESCE((SELECT MAX(id) FROM customers_backup), 0)
);
SET @offset = @max_id + 10000;

SELECT CONCAT('最大ID: ', @max_id, ', 偏移量: ', @offset) AS info;

-- 步骤5: 将 customers_backup（供应商数据）插入到 vendors 表
INSERT INTO `vendors` (id, code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by)
SELECT 
    id + @offset AS id,
    code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by
FROM `customers_backup`;

-- 步骤6: 创建 vendor_id 映射表（用于更新 invoices）
DROP TABLE IF EXISTS `vendor_id_map`;
CREATE TABLE `vendor_id_map` (
    old_id BIGINT PRIMARY KEY,
    new_id BIGINT NOT NULL,
    INDEX idx_old_id (old_id)
);

INSERT INTO `vendor_id_map` (old_id, new_id)
SELECT id, id + @offset FROM `customers_backup`;

-- 步骤7: 更新 invoices 表的 vendor_id
-- 如果 invoices.vendor_id 指向 customers_backup 的 ID，需要更新
UPDATE `invoices` i
INNER JOIN `vendor_id_map` m ON i.vendor_id = m.old_id
SET i.vendor_id = m.new_id;

-- 步骤8: 将 vendors_backup（客户数据）插入到 customers 表
INSERT INTO `customers` (id, code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by)
SELECT 
    id + @offset AS id,
    code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by
FROM `vendors_backup`;

-- 步骤9: 更新 AUTO_INCREMENT
SET @new_auto_increment = @offset + @max_id + 1000;
SET @sql1 = CONCAT('ALTER TABLE `vendors` AUTO_INCREMENT = ', @new_auto_increment);
PREPARE stmt1 FROM @sql1;
EXECUTE stmt1;
DEALLOCATE PREPARE stmt1;

SET @sql2 = CONCAT('ALTER TABLE `customers` AUTO_INCREMENT = ', @new_auto_increment);
PREPARE stmt2 FROM @sql2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

-- 步骤10: 清理临时表
DROP TABLE IF EXISTS `vendor_id_map`;

-- ============================================
-- 验证结果
-- ============================================
SELECT '=== 数据交换完成 ===' AS status;

-- 检查 vendors 表（应该是供应商数据，来自 customers_backup）
SELECT 'vendors 表（供应商）' AS table_name, COUNT(*) AS count FROM `vendors`;
SELECT * FROM `vendors` ORDER BY id LIMIT 5;

-- 检查 customers 表（应该是客户数据，来自 vendors_backup）
SELECT 'customers 表（客户）' AS table_name, COUNT(*) AS count FROM `customers`;
SELECT * FROM `customers` ORDER BY id LIMIT 5;

-- 检查 invoices 表的关联
SELECT 
    'invoices 关联检查' AS check_type,
    COUNT(*) AS total_invoices,
    COUNT(v.id) AS invoices_with_vendor,
    COUNT(*) - COUNT(v.id) AS invoices_without_vendor
FROM invoices i
LEFT JOIN vendors v ON v.id = i.vendor_id;

-- 显示一些 invoices 和 vendors 的关联示例
SELECT 
    i.id AS invoice_id,
    i.bill_no,
    i.vendor_id,
    v.name AS vendor_name,
    CASE WHEN v.id IS NULL THEN '未找到供应商' ELSE '关联正常' END AS status
FROM invoices i
LEFT JOIN vendors v ON v.id = i.vendor_id
LIMIT 10;


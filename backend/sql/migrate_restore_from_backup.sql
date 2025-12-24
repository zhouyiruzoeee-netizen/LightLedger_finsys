-- ============================================
-- 从备份表恢复正确的数据
-- vendors_backup 有供应商数据 -> 放到 vendors 表
-- customers_backup 有客户数据 -> 放到 customers 表
-- ============================================

-- 步骤1: 检查备份表数据量
SELECT 
    'vendors_backup (供应商数据)' AS table_info,
    COUNT(*) AS count
FROM vendors_backup
UNION ALL
SELECT 
    'customers_backup (客户数据)' AS table_info,
    COUNT(*) AS count
FROM customers_backup;

-- 步骤2: 检查当前表的数据量
SELECT 
    'vendors (当前)' AS table_info,
    COUNT(*) AS count
FROM vendors
UNION ALL
SELECT 
    'customers (当前)' AS table_info,
    COUNT(*) AS count
FROM customers;

-- 步骤3: 获取最大 ID 并设置偏移量（避免 ID 冲突）
SET @max_backup_id = GREATEST(
    COALESCE((SELECT MAX(id) FROM vendors_backup), 0),
    COALESCE((SELECT MAX(id) FROM customers_backup), 0)
);
SET @max_current_id = GREATEST(
    COALESCE((SELECT MAX(id) FROM vendors), 0),
    COALESCE((SELECT MAX(id) FROM customers), 0)
);
SET @offset = GREATEST(@max_backup_id, @max_current_id) + 10000;

SELECT CONCAT('备份表最大ID: ', @max_backup_id, ', 当前表最大ID: ', @max_current_id, ', 偏移量: ', @offset) AS info;

-- 步骤4: 创建 ID 映射表（用于更新 invoices 表的 vendor_id）
DROP TABLE IF EXISTS `vendor_id_mapping`;
CREATE TABLE `vendor_id_mapping` (
    old_id BIGINT PRIMARY KEY,
    new_id BIGINT NOT NULL,
    INDEX idx_old_id (old_id)
);

-- 步骤5: 清空当前表
TRUNCATE TABLE `vendors`;
TRUNCATE TABLE `customers`;

-- 步骤6: 将 vendors_backup（供应商数据）插入到 vendors 表
INSERT INTO `vendors` (id, code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by)
SELECT 
    id + @offset AS id,
    code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by
FROM `vendors_backup`;

-- 步骤7: 创建 vendors 的 ID 映射（vendors_backup 的旧 ID -> vendors 的新 ID）
INSERT INTO `vendor_id_mapping` (old_id, new_id)
SELECT id, id + @offset FROM `vendors_backup`;

-- 步骤8: 检查 invoices 表的 vendor_id 是否指向 vendors_backup 的 ID
-- 如果是，需要更新为新的 vendors 表 ID
SELECT 
    'invoices 表 vendor_id 检查' AS check_type,
    COUNT(*) AS total_invoices,
    COUNT(CASE WHEN i.vendor_id IN (SELECT id FROM vendors_backup) THEN 1 END) AS invoices_pointing_to_backup
FROM invoices i;

-- 步骤9: 更新 invoices 表的 vendor_id（如果指向 vendors_backup）
UPDATE `invoices` i
INNER JOIN `vendor_id_mapping` m ON i.vendor_id = m.old_id
SET i.vendor_id = m.new_id;

-- 步骤10: 将 customers_backup（客户数据）插入到 customers 表
INSERT INTO `customers` (id, code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by)
SELECT 
    id + @offset AS id,
    code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by
FROM `customers_backup`;

-- 步骤11: 更新 AUTO_INCREMENT
SET @new_auto_increment = @offset + @max_backup_id + 1000;
SET @sql1 = CONCAT('ALTER TABLE `vendors` AUTO_INCREMENT = ', @new_auto_increment);
PREPARE stmt1 FROM @sql1;
EXECUTE stmt1;
DEALLOCATE PREPARE stmt1;

SET @sql2 = CONCAT('ALTER TABLE `customers` AUTO_INCREMENT = ', @new_auto_increment);
PREPARE stmt2 FROM @sql2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

-- 步骤12: 清理临时表
DROP TABLE IF EXISTS `vendor_id_mapping`;

-- ============================================
-- 验证结果
-- ============================================
SELECT '=== 数据恢复完成 ===' AS status;

-- 检查 vendors 表（应该是供应商数据）
SELECT 'vendors 表（供应商）' AS table_name, COUNT(*) AS count FROM `vendors`;
SELECT * FROM `vendors` ORDER BY id LIMIT 5;

-- 检查 customers 表（应该是客户数据）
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

-- 显示 invoices 和 vendors 的关联示例
SELECT 
    i.id AS invoice_id,
    i.bill_no,
    i.vendor_id,
    v.name AS vendor_name,
    v.code AS vendor_code,
    CASE WHEN v.id IS NULL THEN '❌ 未找到供应商' ELSE '✅ 关联正常' END AS status
FROM invoices i
LEFT JOIN vendors v ON v.id = i.vendor_id
ORDER BY i.id
LIMIT 10;

-- 检查 code 前缀，确认数据是否正确
SELECT 
    'vendors 表 code 前缀检查' AS check_type,
    SUM(CASE WHEN code LIKE 'SUP-%' OR code LIKE 'VENDOR%' THEN 1 ELSE 0 END) AS vendor_codes,
    SUM(CASE WHEN code LIKE 'CUS-%' OR code LIKE 'CUST%' THEN 1 ELSE 0 END) AS customer_codes
FROM vendors;

SELECT 
    'customers 表 code 前缀检查' AS check_type,
    SUM(CASE WHEN code LIKE 'SUP-%' OR code LIKE 'VENDOR%' THEN 1 ELSE 0 END) AS vendor_codes,
    SUM(CASE WHEN code LIKE 'CUS-%' OR code LIKE 'CUST%' THEN 1 ELSE 0 END) AS customer_codes
FROM customers;


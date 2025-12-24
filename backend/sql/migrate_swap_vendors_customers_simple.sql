-- ============================================
-- 简单方案：交换 vendors 和 customers 表的数据
-- 执行前请先备份数据库！
-- ============================================

-- 方案说明：
-- 如果 vendors 表里有客户数据，customers 表里有供应商数据
-- 这个脚本会将它们交换过来
-- 
-- 注意：如果两个表的 ID 有重叠，会使用偏移量避免冲突

-- 步骤1: 备份当前数据
DROP TABLE IF EXISTS `vendors_backup`;
CREATE TABLE `vendors_backup` LIKE `vendors`;
INSERT INTO `vendors_backup` SELECT * FROM `vendors`;

DROP TABLE IF EXISTS `customers_backup`;
CREATE TABLE `customers_backup` LIKE `customers`;
INSERT INTO `customers_backup` SELECT * FROM `customers`;

-- 步骤2: 检查 ID 范围
SELECT 
    'vendors' AS table_name,
    MIN(id) AS min_id,
    MAX(id) AS max_id,
    COUNT(*) AS count
FROM vendors
UNION ALL
SELECT 
    'customers' AS table_name,
    MIN(id) AS min_id,
    MAX(id) AS max_id,
    COUNT(*) AS count
FROM customers;

-- 步骤3: 获取最大 ID 并设置偏移量
SET @max_id = GREATEST(
    COALESCE((SELECT MAX(id) FROM vendors), 0),
    COALESCE((SELECT MAX(id) FROM customers), 0)
);
SET @offset = @max_id + 10000;

-- 步骤4: 创建临时表保存 customers 数据（供应商数据，需要移到 vendors）
DROP TABLE IF EXISTS `temp_customers_to_vendors`;
CREATE TABLE `temp_customers_to_vendors` LIKE `customers`;
INSERT INTO `temp_customers_to_vendors` SELECT * FROM `customers`;

-- 步骤5: 创建临时表保存 vendors 数据（客户数据，需要移到 customers）
DROP TABLE IF EXISTS `temp_vendors_to_customers`;
CREATE TABLE `temp_vendors_to_customers` LIKE `vendors`;
INSERT INTO `temp_vendors_to_customers` SELECT * FROM `vendors`;

-- 步骤6: 清空 vendors 表，插入 customers 的数据（供应商数据）
TRUNCATE TABLE `vendors`;
INSERT INTO `vendors` (id, code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by)
SELECT 
    id + @offset AS id,
    code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by
FROM `temp_customers_to_vendors`;

-- 步骤7: 更新 invoices 表的 vendor_id
-- 创建映射表
DROP TABLE IF EXISTS `vendor_id_map`;
CREATE TABLE `vendor_id_map` (
    old_id BIGINT PRIMARY KEY,
    new_id BIGINT NOT NULL
);
INSERT INTO `vendor_id_map` (old_id, new_id)
SELECT id, id + @offset FROM `temp_customers_to_vendors`;

-- 更新 invoices 表
UPDATE `invoices` i
INNER JOIN `vendor_id_map` m ON i.vendor_id = m.old_id
SET i.vendor_id = m.new_id;

-- 步骤8: 清空 customers 表，插入 vendors 的数据（客户数据）
TRUNCATE TABLE `customers`;
INSERT INTO `customers` (id, code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by)
SELECT 
    id + @offset AS id,
    code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by
FROM `temp_vendors_to_customers`;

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
DROP TABLE IF EXISTS `temp_customers_to_vendors`;
DROP TABLE IF EXISTS `temp_vendors_to_customers`;
DROP TABLE IF EXISTS `vendor_id_map`;

-- ============================================
-- 验证结果
-- ============================================
SELECT '=== 数据交换完成 ===' AS status;

-- 检查 vendors 表（应该是供应商数据）
SELECT 'vendors 表' AS table_name, COUNT(*) AS count FROM `vendors`;
SELECT * FROM `vendors` ORDER BY id LIMIT 5;

-- 检查 customers 表（应该是客户数据）
SELECT 'customers 表' AS table_name, COUNT(*) AS count FROM `customers`;
SELECT * FROM `customers` ORDER BY id LIMIT 5;

-- 检查 invoices 表的关联
SELECT 
    'invoices 关联检查' AS check_type,
    COUNT(*) AS total_invoices,
    COUNT(v.id) AS invoices_with_vendor
FROM invoices i
LEFT JOIN vendors v ON v.id = i.vendor_id;

-- 注意：备份表 vendors_backup 和 customers_backup 已创建，可以手动删除
SELECT '备份表已创建: vendors_backup, customers_backup' AS backup_info;


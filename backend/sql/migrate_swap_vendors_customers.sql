-- ============================================
-- 交换 vendors 和 customers 表的数据
-- 执行前请先备份数据库！
-- 
-- 说明：
-- 如果 vendors 表里有客户数据，customers 表里有供应商数据
-- 这个脚本会将它们交换过来
-- ============================================

-- 步骤1: 创建临时表保存 vendors 的数据
DROP TABLE IF EXISTS `vendors_temp`;
CREATE TABLE `vendors_temp` LIKE `vendors`;
INSERT INTO `vendors_temp` SELECT * FROM `vendors`;

-- 步骤2: 创建临时表保存 customers 的数据
DROP TABLE IF EXISTS `customers_temp`;
CREATE TABLE `customers_temp` LIKE `customers`;
INSERT INTO `customers_temp` SELECT * FROM `customers`;

-- 步骤3: 创建 ID 映射表（用于更新 invoices 表的 vendor_id）
DROP TABLE IF EXISTS `id_mapping`;
CREATE TABLE `id_mapping` (
  `table_name` VARCHAR(50) NOT NULL,
  `old_id` BIGINT NOT NULL,
  `new_id` BIGINT NOT NULL,
  PRIMARY KEY (`table_name`, `old_id`)
);

-- 步骤4: 获取最大 ID 值
SET @max_vendor_id = (SELECT COALESCE(MAX(id), 0) FROM `vendors`);
SET @max_customer_id = (SELECT COALESCE(MAX(id), 0) FROM `customers`);
SET @offset = GREATEST(@max_vendor_id, @max_customer_id) + 10000;

-- 步骤5: 生成 ID 映射（customers -> vendors）
INSERT INTO `id_mapping` (table_name, old_id, new_id)
SELECT 'customers_to_vendors', id, id + @offset FROM `customers_temp`;

-- 步骤6: 清空 vendors 表并插入 customers 的数据（使用新 ID）
TRUNCATE TABLE `vendors`;
INSERT INTO `vendors` (id, code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by)
SELECT 
    id + @offset AS id,
    code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by
FROM `customers_temp`;

-- 步骤7: 更新 invoices 表的 vendor_id（如果 invoices 表的 vendor_id 指向 customers 表）
-- 注意：这里假设 invoices.vendor_id 当前指向 customers 表（因为数据是反的）
UPDATE `invoices` i
INNER JOIN `id_mapping` m ON i.vendor_id = m.old_id AND m.table_name = 'customers_to_vendors'
SET i.vendor_id = m.new_id;

-- 步骤8: 清空 customers 表并插入 vendors_temp 的数据（使用新 ID）
TRUNCATE TABLE `customers`;
INSERT INTO `id_mapping` (table_name, old_id, new_id)
SELECT 'vendors_to_customers', id, id + @offset FROM `vendors_temp`;

INSERT INTO `customers` (id, code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by)
SELECT 
    id + @offset AS id,
    code, name, contact_person, contact_phone, contact_email, payment_terms, status, created_at, created_by, updated_at, updated_by
FROM `vendors_temp`;

-- 步骤9: 更新 AUTO_INCREMENT
SET @new_max_id = @offset + GREATEST(@max_vendor_id, @max_customer_id) + 1000;
SET @sql1 = CONCAT('ALTER TABLE `vendors` AUTO_INCREMENT = ', @new_max_id + 1);
PREPARE stmt1 FROM @sql1;
EXECUTE stmt1;
DEALLOCATE PREPARE stmt1;

SET @sql2 = CONCAT('ALTER TABLE `customers` AUTO_INCREMENT = ', @new_max_id + 1);
PREPARE stmt2 FROM @sql2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

-- 步骤10: 清理临时表
DROP TABLE IF EXISTS `vendors_temp`;
DROP TABLE IF EXISTS `customers_temp`;
DROP TABLE IF EXISTS `id_mapping`;

-- ============================================
-- 验证数据交换结果
-- ============================================
-- 检查 vendors 表（应该是供应商数据）
SELECT 'vendors 表数据' AS table_name, COUNT(*) AS record_count FROM `vendors`;
SELECT * FROM `vendors` LIMIT 5;

-- 检查 customers 表（应该是客户数据）
SELECT 'customers 表数据' AS table_name, COUNT(*) AS record_count FROM `customers`;
SELECT * FROM `customers` LIMIT 5;

-- 检查 invoices 表的 vendor_id 是否都指向 vendors 表
SELECT 
    'invoices 关联检查' AS check_type,
    COUNT(*) AS total_invoices,
    COUNT(v.id) AS invoices_with_vendor,
    COUNT(*) - COUNT(v.id) AS invoices_without_vendor
FROM invoices i
LEFT JOIN vendors v ON v.id = i.vendor_id;


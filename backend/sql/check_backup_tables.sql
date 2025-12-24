-- ============================================
-- 检查备份表的内容，确认数据分布
-- ============================================

-- 检查 vendors_backup 表（应该是原来的 vendors 数据）
SELECT 
    'vendors_backup (原vendors表)' AS table_info,
    COUNT(*) AS count,
    GROUP_CONCAT(code ORDER BY id LIMIT 5) AS sample_codes
FROM vendors_backup;

SELECT * FROM vendors_backup LIMIT 3;

-- 检查 customers_backup 表（应该是原来的 customers 数据）
SELECT 
    'customers_backup (原customers表)' AS table_info,
    COUNT(*) AS count,
    GROUP_CONCAT(code ORDER BY id LIMIT 5) AS sample_codes
FROM customers_backup;

SELECT * FROM customers_backup LIMIT 3;

-- 检查当前 vendors 表
SELECT 
    'vendors (当前)' AS table_info,
    COUNT(*) AS count,
    GROUP_CONCAT(code ORDER BY id LIMIT 5) AS sample_codes
FROM vendors;

SELECT * FROM vendors LIMIT 3;

-- 检查当前 customers 表
SELECT 
    'customers (当前)' AS table_info,
    COUNT(*) AS count,
    GROUP_CONCAT(code ORDER BY id LIMIT 5) AS sample_codes
FROM customers;

SELECT * FROM customers LIMIT 3;

-- 判断逻辑：
-- 如果 vendors_backup 里的 code 以 'CUS-' 开头，说明是客户数据，应该放到 customers 表
-- 如果 vendors_backup 里的 code 以 'SUP-' 或 'VENDOR' 开头，说明是供应商数据，应该放到 vendors 表

SELECT 
    'vendors_backup 数据判断' AS check_type,
    SUM(CASE WHEN code LIKE 'CUS-%' OR code LIKE 'CUST%' THEN 1 ELSE 0 END) AS customer_codes,
    SUM(CASE WHEN code LIKE 'SUP-%' OR code LIKE 'VENDOR%' THEN 1 ELSE 0 END) AS vendor_codes
FROM vendors_backup;

SELECT 
    'customers_backup 数据判断' AS check_type,
    SUM(CASE WHEN code LIKE 'CUS-%' OR code LIKE 'CUST%' THEN 1 ELSE 0 END) AS customer_codes,
    SUM(CASE WHEN code LIKE 'SUP-%' OR code LIKE 'VENDOR%' THEN 1 ELSE 0 END) AS vendor_codes
FROM customers_backup;


-- 简化的数据修复脚本

-- 1. 确保有供应商和客户
INSERT IGNORE INTO vendors (code, name, contact_person, contact_phone, status, created_at, created_by)
VALUES ('V001', '测试供应商', '张三', '13800138000', 'active', NOW(), 'system');

INSERT IGNORE INTO customers (code, name, contact_person, contact_phone, status, created_at, created_by)
VALUES ('C001', '测试客户', '李四', '13900139000', 'active', NOW(), 'system');

-- 2. 修复账单的供应商
UPDATE bills SET vendor_id = (SELECT id FROM vendors LIMIT 1)
WHERE vendor_id IS NULL OR vendor_id = 0;

-- 3. 修复发票的客户
UPDATE invoices SET customer_id = (SELECT id FROM customers LIMIT 1)
WHERE customer_id IS NULL OR customer_id = 0;

-- 4. 修复账单明细的科目编码
UPDATE bill_line_items SET account_code = '5001' WHERE account_code IS NULL OR account_code = '';

-- 5. 修复发票明细的科目编码
UPDATE invoice_line_items SET account_code = '4001' WHERE account_code IS NULL OR account_code = '';

-- 6. 删除不平衡的交易
DELETE s FROM splits s
JOIN transactions t ON s.transaction_id = t.id
WHERE t.id IN (
    SELECT tid FROM (
        SELECT t2.id AS tid
        FROM transactions t2
        LEFT JOIN splits s2 ON s2.transaction_id = t2.id
        GROUP BY t2.id
        HAVING ABS(SUM(s2.debit) - SUM(s2.credit)) > 0.01
    ) AS temp
);

DELETE FROM transactions 
WHERE id IN (
    SELECT tid FROM (
        SELECT t2.id AS tid
        FROM transactions t2
        LEFT JOIN splits s2 ON s2.transaction_id = t2.id
        GROUP BY t2.id
        HAVING COUNT(s2.id) = 0 OR ABS(SUM(s2.debit) - SUM(s2.credit)) > 0.01
    ) AS temp
);

-- 7. 验证结果
SELECT '验证交易平衡' AS check_type;
SELECT 
    t.id,
    t.reference,
    COUNT(s.id) AS splits,
    ROUND(SUM(s.debit), 2) AS debit,
    ROUND(SUM(s.credit), 2) AS credit,
    CASE WHEN ABS(SUM(s.debit) - SUM(s.credit)) < 0.01 THEN '✓ 平衡' ELSE '✗ 不平衡' END AS status
FROM transactions t
LEFT JOIN splits s ON s.transaction_id = t.id
GROUP BY t.id
HAVING COUNT(s.id) > 0
ORDER BY t.id;

SELECT '完成！' AS message;


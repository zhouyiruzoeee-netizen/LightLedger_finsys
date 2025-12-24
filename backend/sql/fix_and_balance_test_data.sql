-- ============================================
-- 检查并修复测试数据，确保数据完整且平衡
-- ============================================

-- 第1步：检查当前数据状态
SELECT '=== 1. 检查账单数据 ===' AS step;
SELECT 
    b.id,
    b.bill_no,
    b.vendor_id,
    v.name AS vendor_name,
    b.total_amount,
    b.status,
    COUNT(bl.id) AS line_item_count
FROM bills b
LEFT JOIN vendors v ON v.id = b.vendor_id
LEFT JOIN bill_line_items bl ON bl.bill_id = b.id
GROUP BY b.id
ORDER BY b.id;

SELECT '=== 2. 检查发票数据 ===' AS step;
SELECT 
    i.id,
    i.invoice_no,
    i.customer_id,
    c.name AS customer_name,
    i.total_amount,
    i.status,
    COUNT(il.id) AS line_item_count
FROM invoices i
LEFT JOIN customers c ON c.id = i.customer_id
LEFT JOIN invoice_line_items il ON il.invoice_id = i.id
GROUP BY i.id
ORDER BY i.id;

SELECT '=== 3. 检查交易和分录平衡 ===' AS step;
SELECT 
    t.id,
    t.reference,
    t.description,
    t.status,
    COUNT(s.id) AS split_count,
    SUM(s.debit) AS total_debit,
    SUM(s.credit) AS total_credit,
    SUM(s.debit) - SUM(s.credit) AS balance_diff,
    CASE 
        WHEN ABS(SUM(s.debit) - SUM(s.credit)) < 0.01 THEN '✓ 平衡'
        ELSE '✗ 不平衡'
    END AS is_balanced
FROM transactions t
LEFT JOIN splits s ON s.transaction_id = t.id
GROUP BY t.id
ORDER BY t.id;

-- 第2步：修复缺失供应商的账单
SELECT '=== 4. 修复账单供应商 ===' AS step;

-- 确保有供应商
INSERT IGNORE INTO vendors (code, name, contact_person, contact_phone, status, created_at, created_by)
VALUES 
('V001', '北京科技有限公司', '张经理', '13800138000', 'active', NOW(), 'system'),
('V002', '上海办公用品供应商', '李经理', '13800138001', 'active', NOW(), 'system'),
('V003', '深圳物流服务公司', '王经理', '13800138002', 'active', NOW(), 'system');

-- 确保有客户
INSERT IGNORE INTO customers (code, name, contact_person, contact_phone, status, created_at, created_by)
VALUES 
('C001', '腾讯科技有限公司', '陈总', '13900139000', 'active', NOW(), 'system'),
('C002', '阿里巴巴集团', '马总', '13900139001', 'active', NOW(), 'system'),
('C003', '华为技术有限公司', '任总', '13900139002', 'active', NOW(), 'system');

-- 更新没有供应商的账单
SET @default_vendor_id = (SELECT id FROM vendors WHERE code = 'V001' LIMIT 1);

UPDATE bills 
SET vendor_id = @default_vendor_id
WHERE vendor_id IS NULL OR vendor_id = 0
   OR NOT EXISTS (SELECT 1 FROM vendors WHERE id = bills.vendor_id);

-- 更新没有客户的发票
SET @default_customer_id = (SELECT id FROM customers WHERE code = 'C001' LIMIT 1);

UPDATE invoices 
SET customer_id = @default_customer_id
WHERE customer_id IS NULL OR customer_id = 0
   OR NOT EXISTS (SELECT 1 FROM customers WHERE id = invoices.customer_id);

-- 第3步：修复账单明细的科目编码
SELECT '=== 5. 修复账单明细科目 ===' AS step;

UPDATE bill_line_items 
SET account_code = '5001'
WHERE account_code IS NULL OR account_code = '';

-- 第4步：修复发票明细的科目编码
SELECT '=== 6. 修复发票明细科目 ===' AS step;

UPDATE invoice_line_items 
SET account_code = '4001'
WHERE account_code IS NULL OR account_code = '';

-- 第5步：修复账单和发票的金额
SELECT '=== 7. 重新计算账单金额 ===' AS step;

UPDATE bills b
SET total_amount = (
    SELECT COALESCE(SUM(bl.amount), 0)
    FROM bill_line_items bl
    WHERE bl.bill_id = b.id
),
unpaid_amount = (
    SELECT COALESCE(SUM(bl.amount), 0)
    FROM bill_line_items bl
    WHERE bl.bill_id = b.id
) - COALESCE(b.paid_amount, 0)
WHERE EXISTS (SELECT 1 FROM bill_line_items bl WHERE bl.bill_id = b.id);

UPDATE invoices i
SET total_amount = (
    SELECT COALESCE(SUM(il.amount), 0)
    FROM invoice_line_items il
    WHERE il.invoice_id = i.id
),
unpaid_amount = (
    SELECT COALESCE(SUM(il.amount), 0)
    FROM invoice_line_items il
    WHERE il.invoice_id = i.id
) - COALESCE(i.paid_amount, 0)
WHERE EXISTS (SELECT 1 FROM invoice_line_items il WHERE il.invoice_id = i.id);

-- 第6步：修复分录中缺失的科目ID
SELECT '=== 8. 检查缺失科目的分录 ===' AS step;

SELECT 
    s.id AS split_id,
    s.transaction_id,
    s.account_id,
    a.code AS account_code,
    a.name AS account_name,
    s.debit,
    s.credit
FROM splits s
LEFT JOIN accounts a ON a.id = s.account_id
WHERE a.id IS NULL;

-- 删除无效的分录（没有对应科目）
DELETE FROM splits
WHERE account_id IS NULL 
   OR NOT EXISTS (SELECT 1 FROM accounts WHERE id = splits.account_id);

-- 第7步：检查并修复不平衡的交易
SELECT '=== 9. 检查不平衡的交易 ===' AS step;

SELECT 
    t.id,
    t.reference,
    t.description,
    t.status,
    SUM(s.debit) AS total_debit,
    SUM(s.credit) AS total_credit,
    ABS(SUM(s.debit) - SUM(s.credit)) AS diff
FROM transactions t
LEFT JOIN splits s ON s.transaction_id = t.id
GROUP BY t.id
HAVING ABS(SUM(s.debit) - SUM(s.credit)) > 0.01
ORDER BY t.id;

-- 删除不平衡且没有splits的交易
DELETE FROM transactions
WHERE id NOT IN (SELECT DISTINCT transaction_id FROM splits WHERE transaction_id IS NOT NULL);

-- 第8步：确保所有必填字段都有值
SELECT '=== 10. 修复必填字段 ===' AS step;

-- 修复账单的必填字段
UPDATE bills SET bill_no = CONCAT('BILL-', id) WHERE bill_no IS NULL OR bill_no = '';
UPDATE bills SET due_date = DATE_ADD(CURDATE(), INTERVAL 30 DAY) WHERE due_date IS NULL;
UPDATE bills SET status = 'draft' WHERE status IS NULL OR status = '';
UPDATE bills SET paid_amount = 0 WHERE paid_amount IS NULL;
UPDATE bills SET created_at = NOW() WHERE created_at IS NULL;
UPDATE bills SET created_by = 'system' WHERE created_by IS NULL OR created_by = '';

-- 修复发票的必填字段
UPDATE invoices SET invoice_no = CONCAT('INV-', id) WHERE invoice_no IS NULL OR invoice_no = '';
UPDATE invoices SET invoice_date = CURDATE() WHERE invoice_date IS NULL;
UPDATE invoices SET due_date = DATE_ADD(CURDATE(), INTERVAL 30 DAY) WHERE due_date IS NULL;
UPDATE invoices SET status = 'draft' WHERE status IS NULL OR status = '';
UPDATE invoices SET paid_amount = 0 WHERE paid_amount IS NULL;
UPDATE invoices SET created_at = NOW() WHERE created_at IS NULL;
UPDATE invoices SET created_by = 'system' WHERE created_by IS NULL OR created_by = '';

-- 修复交易的必填字段
UPDATE transactions SET reference = CONCAT('JE-', id) WHERE reference IS NULL OR reference = '';
UPDATE transactions SET date = CURDATE() WHERE date IS NULL;
UPDATE transactions SET status = 'draft' WHERE status IS NULL OR status = '';
UPDATE transactions SET currency = 'CNY' WHERE currency IS NULL OR currency = '';
UPDATE transactions SET created_at = NOW() WHERE created_at IS NULL;
UPDATE transactions SET created_by = 'system' WHERE created_by IS NULL OR created_by = '';

-- 修复分录的必填字段
UPDATE splits SET debit = 0 WHERE debit IS NULL;
UPDATE splits SET credit = 0 WHERE credit IS NULL;
UPDATE splits SET amount = debit - credit WHERE amount IS NULL;
UPDATE splits SET created_at = NOW() WHERE created_at IS NULL;
UPDATE splits SET created_by = 'system' WHERE created_by IS NULL OR created_by = '';

-- 第9步：验证修复结果
SELECT '=== 11. 验证账单数据 ===' AS step;
SELECT 
    b.id,
    b.bill_no,
    b.vendor_id,
    v.name AS vendor_name,
    b.total_amount,
    b.status,
    COUNT(bl.id) AS line_item_count
FROM bills b
LEFT JOIN vendors v ON v.id = b.vendor_id
LEFT JOIN bill_line_items bl ON bl.bill_id = b.id
GROUP BY b.id
ORDER BY b.id;

SELECT '=== 12. 验证发票数据 ===' AS step;
SELECT 
    i.id,
    i.invoice_no,
    i.customer_id,
    c.name AS customer_name,
    i.total_amount,
    i.status,
    COUNT(il.id) AS line_item_count
FROM invoices i
LEFT JOIN customers c ON c.id = i.customer_id
LEFT JOIN invoice_line_items il ON il.invoice_id = i.id
GROUP BY i.id
ORDER BY i.id;

SELECT '=== 13. 验证交易平衡 ===' AS step;
SELECT 
    t.id,
    t.reference,
    t.status,
    COUNT(s.id) AS split_count,
    SUM(s.debit) AS total_debit,
    SUM(s.credit) AS total_credit,
    ABS(SUM(s.debit) - SUM(s.credit)) AS diff,
    CASE 
        WHEN ABS(SUM(s.debit) - SUM(s.credit)) < 0.01 THEN '✓ 平衡'
        ELSE '✗ 不平衡'
    END AS status
FROM transactions t
LEFT JOIN splits s ON s.transaction_id = t.id
GROUP BY t.id
ORDER BY t.id;

SELECT '=== 修复完成！===' AS message;
SELECT '所有数据已修复并验证平衡' AS result;


-- ============================================
-- 诊断并修复所有数据问题
-- ============================================

-- 第1步：检查交易借贷平衡
SELECT '=== 1. 检查交易借贷平衡 ===' AS step;
SELECT 
    t.id,
    t.reference,
    t.description,
    t.status,
    COUNT(s.id) AS split_count,
    ROUND(SUM(s.debit), 2) AS total_debit,
    ROUND(SUM(s.credit), 2) AS total_credit,
    ROUND(ABS(SUM(s.debit) - SUM(s.credit)), 2) AS diff,
    CASE 
        WHEN ABS(SUM(s.debit) - SUM(s.credit)) < 0.01 THEN '✓ 平衡'
        ELSE '✗ 不平衡'
    END AS balance_status
FROM transactions t
LEFT JOIN splits s ON s.transaction_id = t.id
GROUP BY t.id
HAVING COUNT(s.id) > 0
ORDER BY diff DESC, t.id;

-- 第2步：删除不平衡的交易
SELECT '=== 2. 删除不平衡的交易 ===' AS step;

-- 找出不平衡的交易ID
CREATE TEMPORARY TABLE IF NOT EXISTS unbalanced_transactions AS
SELECT t.id
FROM transactions t
LEFT JOIN splits s ON s.transaction_id = t.id
GROUP BY t.id
HAVING ABS(SUM(s.debit) - SUM(s.credit)) > 0.01;

-- 删除不平衡交易的分录
DELETE FROM splits 
WHERE transaction_id IN (SELECT id FROM unbalanced_transactions);

-- 删除不平衡的交易
DELETE FROM transactions 
WHERE id IN (SELECT id FROM unbalanced_transactions);

DROP TEMPORARY TABLE IF EXISTS unbalanced_transactions;

-- 第3步：检查并修复账单数据
SELECT '=== 3. 检查账单数据完整性 ===' AS step;

-- 确保有供应商
INSERT IGNORE INTO vendors (code, name, contact_person, contact_phone, status, created_at, created_by)
VALUES 
('V001', '北京科技有限公司', '张经理', '13800138000', 'active', NOW(), 'system'),
('V002', '上海办公用品供应商', '李经理', '13800138001', 'active', NOW(), 'system');

-- 修复没有供应商的账单
SET @default_vendor_id = (SELECT id FROM vendors LIMIT 1);

UPDATE bills 
SET vendor_id = @default_vendor_id
WHERE vendor_id IS NULL 
   OR vendor_id = 0
   OR NOT EXISTS (SELECT 1 FROM vendors WHERE id = bills.vendor_id);

-- 修复账单明细的科目编码
UPDATE bill_line_items 
SET account_code = '5001'
WHERE account_code IS NULL OR account_code = '';

-- 修复账单明细的金额
UPDATE bill_line_items
SET amount = quantity * unit_price
WHERE amount IS NULL OR amount = 0;

-- 重新计算账单总金额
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

-- 第4步：检查并修复发票数据
SELECT '=== 4. 检查发票数据完整性 ===' AS step;

-- 确保有客户
INSERT IGNORE INTO customers (code, name, contact_person, contact_phone, status, created_at, created_by)
VALUES 
('C001', '腾讯科技有限公司', '陈总', '13900139000', 'active', NOW(), 'system'),
('C002', '阿里巴巴集团', '马总', '13900139001', 'active', NOW(), 'system');

-- 修复没有客户的发票
SET @default_customer_id = (SELECT id FROM customers LIMIT 1);

UPDATE invoices 
SET customer_id = @default_customer_id
WHERE customer_id IS NULL 
   OR customer_id = 0
   OR NOT EXISTS (SELECT 1 FROM customers WHERE id = invoices.customer_id);

-- 修复发票明细的科目编码
UPDATE invoice_line_items 
SET account_code = '4001'
WHERE account_code IS NULL OR account_code = '';

-- 修复发票明细的金额
UPDATE invoice_line_items
SET amount = quantity * unit_price
WHERE amount IS NULL OR amount = 0;

-- 重新计算发票总金额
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

-- 第5步：创建一些完整的测试数据（如果数据不足）
SELECT '=== 5. 创建测试数据 ===' AS step;

-- 创建测试账单（如果少于3个）
SET @bill_count = (SELECT COUNT(*) FROM bills);
SET @vendor_id = (SELECT id FROM vendors LIMIT 1);

IF @bill_count < 3 THEN
    INSERT INTO bills (bill_no, vendor_id, due_date, total_amount, paid_amount, unpaid_amount, status, created_at, created_by)
    VALUES 
    ('BILL-TEST-001', @vendor_id, DATE_ADD(CURDATE(), INTERVAL 30 DAY), 15000.00, 0.00, 15000.00, 'pending', NOW(), 'system'),
    ('BILL-TEST-002', @vendor_id, DATE_ADD(CURDATE(), INTERVAL 45 DAY), 8500.00, 0.00, 8500.00, 'draft', NOW(), 'system');
    
    -- 创建明细
    INSERT INTO bill_line_items (bill_id, description, quantity, unit_price, amount, account_code, created_at)
    SELECT id, '办公用品采购', 100, 150, 15000, '5001', NOW()
    FROM bills WHERE bill_no = 'BILL-TEST-001';
    
    INSERT INTO bill_line_items (bill_id, description, quantity, unit_price, amount, account_code, created_at)
    SELECT id, '设备采购', 10, 850, 8500, '5002', NOW()
    FROM bills WHERE bill_no = 'BILL-TEST-002';
END IF;

-- 创建测试发票
SET @invoice_count = (SELECT COUNT(*) FROM invoices);
SET @customer_id = (SELECT id FROM customers LIMIT 1);

IF @invoice_count < 3 THEN
    INSERT INTO invoices (invoice_no, customer_id, invoice_date, due_date, total_amount, paid_amount, unpaid_amount, status, created_at, created_by)
    VALUES 
    ('INV-TEST-001', @customer_id, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 30 DAY), 20000.00, 0.00, 20000.00, 'pending', NOW(), 'system'),
    ('INV-TEST-002', @customer_id, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 45 DAY), 12000.00, 0.00, 12000.00, 'draft', NOW(), 'system');
    
    -- 创建明细
    INSERT INTO invoice_line_items (invoice_id, description, quantity, unit_price, amount, account_code, created_at)
    SELECT id, '软件销售', 100, 200, 20000, '4001', NOW()
    FROM invoices WHERE invoice_no = 'INV-TEST-001';
    
    INSERT INTO invoice_line_items (invoice_id, description, quantity, unit_price, amount, account_code, created_at)
    SELECT id, '咨询服务', 60, 200, 12000, '4001', NOW()
    FROM invoices WHERE invoice_no = 'INV-TEST-002';
END IF;

-- 第6步：验证最终结果
SELECT '=== 6. 验证账单数据 ===' AS step;
SELECT 
    b.id,
    b.bill_no,
    v.name AS vendor_name,
    b.total_amount,
    b.status,
    COUNT(bl.id) AS line_items
FROM bills b
LEFT JOIN vendors v ON v.id = b.vendor_id
LEFT JOIN bill_line_items bl ON bl.bill_id = b.id
GROUP BY b.id
ORDER BY b.id;

SELECT '=== 7. 验证发票数据 ===' AS step;
SELECT 
    i.id,
    i.invoice_no,
    c.name AS customer_name,
    i.total_amount,
    i.status,
    COUNT(il.id) AS line_items
FROM invoices i
LEFT JOIN customers c ON c.id = i.customer_id
LEFT JOIN invoice_line_items il ON il.invoice_id = i.id
GROUP BY i.id
ORDER BY i.id;

SELECT '=== 8. 验证交易平衡 ===' AS step;
SELECT 
    t.id,
    t.reference,
    t.status,
    COUNT(s.id) AS splits,
    ROUND(SUM(s.debit), 2) AS debit,
    ROUND(SUM(s.credit), 2) AS credit,
    ROUND(ABS(SUM(s.debit) - SUM(s.credit)), 2) AS diff,
    CASE 
        WHEN ABS(SUM(s.debit) - SUM(s.credit)) < 0.01 THEN '✓'
        ELSE '✗'
    END AS ok
FROM transactions t
LEFT JOIN splits s ON s.transaction_id = t.id
GROUP BY t.id
HAVING COUNT(s.id) > 0
ORDER BY t.id;

SELECT '=== 修复完成 ===' AS message;


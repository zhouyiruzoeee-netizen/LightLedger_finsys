-- 检查付款处理可用的账单

-- 1. 查看所有账单及状态
SELECT 
    '所有账单' AS check_type,
    id,
    bill_no,
    vendor_id,
    total_amount,
    paid_amount,
    unpaid_amount,
    status,
    due_date,
    created_at
FROM bills
ORDER BY created_at DESC;

-- 2. 查看待付款账单（付款处理应该显示的）
SELECT 
    '待付款账单' AS check_type,
    b.id,
    b.bill_no,
    b.vendor_id,
    v.name AS vendor_name,
    b.total_amount,
    b.paid_amount,
    b.unpaid_amount,
    b.status,
    b.due_date
FROM bills b
LEFT JOIN vendors v ON v.id = b.vendor_id
WHERE b.status IN ('draft', 'pending', 'partial')
ORDER BY b.due_date;

-- 3. 检查供应商表
SELECT 
    '供应商列表' AS check_type,
    id,
    code,
    name,
    status
FROM vendors
ORDER BY id;

-- 4. 如果没有账单，创建一些测试数据
-- 取消注释以下代码来创建测试账单

/*
-- 确保有供应商
INSERT IGNORE INTO vendors (code, name, contact_person, contact_phone, status, created_at, created_by)
VALUES 
('V001', '测试供应商A', '张三', '13800138000', 'active', NOW(), 'system'),
('V002', '测试供应商B', '李四', '13800138001', 'active', NOW(), 'system');

-- 创建测试账单
INSERT INTO bills (bill_no, vendor_id, due_date, total_amount, paid_amount, unpaid_amount, status, created_at, created_by)
SELECT 
    'BILL-TEST-001',
    v.id,
    DATE_ADD(CURDATE(), INTERVAL 30 DAY),
    15000.00,
    0.00,
    15000.00,
    'pending',
    NOW(),
    'system'
FROM vendors v WHERE v.code = 'V001' LIMIT 1;

-- 创建账单明细
INSERT INTO bill_line_items (bill_id, description, quantity, unit_price, amount, account_code, created_at)
SELECT 
    b.id,
    '测试采购项目',
    10,
    1500.00,
    15000.00,
    '5001',
    NOW()
FROM bills b WHERE b.bill_no = 'BILL-TEST-001' LIMIT 1;
*/


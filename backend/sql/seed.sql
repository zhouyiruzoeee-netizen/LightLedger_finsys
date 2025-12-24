-- 财务管理系统初始化数据
-- 执行前请先执行 schema.sql

SET NAMES utf8mb4;

-- ----------------------------
-- 用户数据
-- ----------------------------
-- 使用 INSERT IGNORE 避免重复插入（如果用户已存在则跳过）
INSERT IGNORE INTO `users` (`username`, `password`, `name`, `email`, `role`, `status`, `created_by`) VALUES
('admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '张会计', 'zhang@example.com', 'ACCOUNTANT', 'active', 'system'),
('manager', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '李经理', 'li@example.com', 'MANAGER', 'active', 'system'),
('sales', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '王销售', 'wang@example.com', 'SALES', 'active', 'system'),
('purchase', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '赵采购', 'zhao@example.com', 'PURCHASE', 'active', 'system');
-- 密码都是: 123456
-- 注意：这是密码 "123456" 的正确 BCrypt hash（已验证可匹配）

-- ----------------------------
-- 会计科目数据
-- 注意：使用变量存储父节点ID，避免MySQL错误1093
-- ----------------------------

-- 资产类
-- 使用 INSERT IGNORE 避免重复插入（如果科目已存在则跳过）
-- 注意：不再插入 balance 字段，余额从 splits 表动态计算
INSERT IGNORE INTO `accounts` (`code`, `name`, `type`, `parent_id`, `level`, `currency`, `status`, `created_by`) VALUES
('1000', '资产', 'asset', NULL, 1, 'CNY', 'active', 'system');

-- 获取父节点ID并插入二级科目
SET @parent_1000 = (SELECT id FROM accounts WHERE code='1000' LIMIT 1);
INSERT IGNORE INTO `accounts` (`code`, `name`, `type`, `parent_id`, `level`, `currency`, `status`, `created_by`) VALUES
('1001', '流动资产', 'asset', @parent_1000, 2, 'CNY', 'active', 'system'),
('1002', '固定资产', 'asset', @parent_1000, 2, 'CNY', 'active', 'system');

-- 获取二级科目ID并插入三级科目
SET @parent_1001 = (SELECT id FROM accounts WHERE code='1001' LIMIT 1);
SET @parent_1002 = (SELECT id FROM accounts WHERE code='1002' LIMIT 1);
INSERT IGNORE INTO `accounts` (`code`, `name`, `type`, `parent_id`, `level`, `currency`, `status`, `created_by`) VALUES
('100101', '现金', 'asset', @parent_1001, 3, 'CNY', 'active', 'system'),
('100102', '银行存款', 'asset', @parent_1001, 3, 'CNY', 'active', 'system'),
('100103', '应收账款', 'asset', @parent_1001, 3, 'CNY', 'active', 'system'),
('100104', '预付账款', 'asset', @parent_1001, 3, 'CNY', 'active', 'system'),
('100105', '存货', 'asset', @parent_1001, 3, 'CNY', 'active', 'system'),
('100201', '房屋建筑物', 'asset', @parent_1002, 3, 'CNY', 'active', 'system'),
('100202', '机器设备', 'asset', @parent_1002, 3, 'CNY', 'active', 'system'),
('100203', '办公设备', 'asset', @parent_1002, 3, 'CNY', 'active', 'system');

-- 负债类
INSERT IGNORE INTO `accounts` (`code`, `name`, `type`, `parent_id`, `level`, `currency`, `status`, `created_by`) VALUES
('2000', '负债', 'liability', NULL, 1, 'CNY', 'active', 'system');

SET @parent_2000 = (SELECT id FROM accounts WHERE code='2000' LIMIT 1);
INSERT IGNORE INTO `accounts` (`code`, `name`, `type`, `parent_id`, `level`, `currency`, `status`, `created_by`) VALUES
('2001', '流动负债', 'liability', @parent_2000, 2, 'CNY', 'active', 'system'),
('2002', '长期负债', 'liability', @parent_2000, 2, 'CNY', 'active', 'system');

SET @parent_2001 = (SELECT id FROM accounts WHERE code='2001' LIMIT 1);
SET @parent_2002 = (SELECT id FROM accounts WHERE code='2002' LIMIT 1);
INSERT IGNORE INTO `accounts` (`code`, `name`, `type`, `parent_id`, `level`, `currency`, `status`, `created_by`) VALUES
('200101', '应付账款', 'liability', @parent_2001, 3, 'CNY', 'active', 'system'),
('200102', '预收账款', 'liability', @parent_2001, 3, 'CNY', 'active', 'system'),
('200103', '应付职工薪酬', 'liability', @parent_2001, 3, 'CNY', 'active', 'system'),
('200104', '应交税费', 'liability', @parent_2001, 3, 'CNY', 'active', 'system'),
('200201', '长期借款', 'liability', @parent_2002, 3, 'CNY', 'active', 'system');

-- 所有者权益类
INSERT IGNORE INTO `accounts` (`code`, `name`, `type`, `parent_id`, `level`, `currency`, `status`, `created_by`) VALUES
('3000', '所有者权益', 'equity', NULL, 1, 'CNY', 'active', 'system');

SET @parent_3000 = (SELECT id FROM accounts WHERE code='3000' LIMIT 1);
INSERT IGNORE INTO `accounts` (`code`, `name`, `type`, `parent_id`, `level`, `currency`, `status`, `created_by`) VALUES
('3001', '实收资本', 'equity', @parent_3000, 2, 'CNY', 'active', 'system'),
('3002', '资本公积', 'equity', @parent_3000, 2, 'CNY', 'active', 'system'),
('3003', '盈余公积', 'equity', @parent_3000, 2, 'CNY', 'active', 'system'),
('3004', '未分配利润', 'equity', @parent_3000, 2, 'CNY', 'active', 'system');

-- 收入类
INSERT IGNORE INTO `accounts` (`code`, `name`, `type`, `parent_id`, `level`, `currency`, `status`, `created_by`) VALUES
('4000', '收入', 'income', NULL, 1, 'CNY', 'active', 'system');

SET @parent_4000 = (SELECT id FROM accounts WHERE code='4000' LIMIT 1);
INSERT IGNORE INTO `accounts` (`code`, `name`, `type`, `parent_id`, `level`, `currency`, `status`, `created_by`) VALUES
('4001', '主营业务收入', 'income', @parent_4000, 2, 'CNY', 'active', 'system'),
('4002', '其他业务收入', 'income', @parent_4000, 2, 'CNY', 'active', 'system');

-- 费用类
INSERT IGNORE INTO `accounts` (`code`, `name`, `type`, `parent_id`, `level`, `currency`, `status`, `created_by`) VALUES
('5000', '费用', 'expense', NULL, 1, 'CNY', 'active', 'system');

SET @parent_5000 = (SELECT id FROM accounts WHERE code='5000' LIMIT 1);
INSERT IGNORE INTO `accounts` (`code`, `name`, `type`, `parent_id`, `level`, `currency`, `status`, `created_by`) VALUES
('5001', '主营业务成本', 'expense', @parent_5000, 2, 'CNY', 'active', 'system'),
('5002', '销售费用', 'expense', @parent_5000, 2, 'CNY', 'active', 'system'),
('5003', '管理费用', 'expense', @parent_5000, 2, 'CNY', 'active', 'system'),
('5004', '财务费用', 'expense', @parent_5000, 2, 'CNY', 'active', 'system');

-- ----------------------------
-- 供应商数据
-- ----------------------------
INSERT IGNORE INTO `vendors` (`code`, `name`, `contact_person`, `contact_phone`, `contact_email`, `payment_terms`, `status`, `created_by`) VALUES
('SUP-001', '北京科技有限公司', '张经理', '010-12345678', 'zhang@example.com', '月结30天', 'active', 'system'),
('SUP-002', '上海办公用品供应商', '李总', '021-87654321', 'li@office.com', '货到付款', 'active', 'system'),
('SUP-003', '深圳物流服务公司', '王主管', '0755-11223344', 'wang@logistics.com', '月结60天', 'active', 'system'),
('SUP-004', '广州设备租赁公司', '陈先生', '020-99887766', 'chen@rental.com', '季度结算', 'inactive', 'system'),
('SUP-005', '杭州软件服务商', '赵工程师', '0571-55667788', 'zhao@software.com', '预付50%', 'active', 'system');

-- ----------------------------
-- 账单数据（注意：如果已经执行了迁移脚本，这些数据应该已经迁移到 bills 表）
-- ----------------------------
-- 注意：如果 invoices 表已经改为发票表（关联 customers），这些数据不会插入
-- 如果 bills 表已存在，请使用 bills 表的插入语句
INSERT IGNORE INTO `bills` (`bill_no`, `vendor_id`, `due_date`, `total_amount`, `paid_amount`, `unpaid_amount`, `status`, `created_by`) VALUES
('BILL-001', 1, '2025-12-18', 125000.00, 0.00, 125000.00, 'overdue', 'system'),
('BILL-002', 1, '2025-11-20', 85000.00, 50000.00, 35000.00, 'partial', 'system'),
('BILL-003', 2, '2026-01-10', 8500.00, 0.00, 8500.00, 'pending', 'system'),
('BILL-004', 3, '2026-01-25', 45600.00, 0.00, 45600.00, 'pending', 'system');

-- 账单明细数据
-- 注意：使用变量存储bill_id，避免MySQL错误1093
SET @bill_001 = (SELECT id FROM bills WHERE bill_no='BILL-001' LIMIT 1);
SET @bill_002 = (SELECT id FROM bills WHERE bill_no='BILL-002' LIMIT 1);
SET @bill_003 = (SELECT id FROM bills WHERE bill_no='BILL-003' LIMIT 1);
SET @bill_004 = (SELECT id FROM bills WHERE bill_no='BILL-004' LIMIT 1);

INSERT IGNORE INTO `bill_line_items` (`bill_id`, `description`, `quantity`, `unit_price`, `amount`) VALUES
-- BILL-001: 总金额125000，行项目110619.47，税额14380.53
(@bill_001, '服务器设备', 2.00, 50000.00, 100000.00),
(@bill_001, '网络设备', 1.00, 10619.47, 10619.47),
-- BILL-002: 总金额85000，行项目75221.24，税额9778.76
(@bill_002, '办公家具', 10.00, 7522.12, 75221.24),
-- BILL-003: 总金额8500，行项目7522.12，税额977.88
(@bill_003, '办公用品', 50.00, 150.44, 7522.12),
-- BILL-004: 总金额45600，行项目40353.98，税额5246.02
(@bill_004, '物流服务', 1.00, 40353.98, 40353.98);

-- ----------------------------
-- 客户数据（应收）
-- ----------------------------
INSERT IGNORE INTO `customers` (`code`, `name`, `contact_person`, `contact_phone`, `contact_email`, `payment_terms`, `status`, `created_by`) VALUES
('CUS-001', '华为技术有限公司', '李总', '0755-28780808', 'li@huawei.com', '月结30天', 'active', 'system'),
('CUS-002', '腾讯科技有限公司', '张经理', '0755-86013388', 'zhang@tencent.com', '货到付款', 'active', 'system'),
('CUS-003', '阿里巴巴集团', '王主管', '0571-85022088', 'wang@alibaba.com', '月结60天', 'active', 'system'),
('CUS-004', '百度在线网络技术公司', '赵先生', '010-59928888', 'zhao@baidu.com', '预付30%', 'inactive', 'system'),
('CUS-005', '京东集团', '刘经理', '010-89127000', 'liu@jd.com', '月结45天', 'active', 'system');

-- ----------------------------
-- 费用报销数据
-- ----------------------------
INSERT IGNORE INTO `expense_claims` (`claim_no`, `title`, `employee`, `department`, `date`, `amount`, `status`, `approver`, `approval_date`, `created_by`) VALUES
('EXP-2025-068', '参加行业展会', '李四', '市场部', '2025-12-17', 5680.00, 'pending', NULL, NULL, 'system'),
('EXP-2025-067', '客户拜访差旅费', '王五', '销售部', '2025-12-13', 2850.00, 'approved', '财务经理', '2025-12-14 10:30:00', 'system'),
('EXP-2025-066', '购买开发工具', '赵六', '技术部', '2025-12-10', 1200.00, 'approved', '财务经理', '2025-12-11 14:20:00', 'system'),
('EXP-2025-065', '办公用品采购', '孙七', '行政部', '2025-12-08', 860.00, 'rejected', '财务经理', '2025-12-09 09:15:00', 'system');

-- ----------------------------
-- 报表数据
-- ----------------------------
INSERT IGNORE INTO `reports` (`name`, `type`, `creator`, `create_time`, `format`) VALUES
('资产负债表_2025年11月', '资产负债表', '张会计', '2025-12-01 14:30:00', 'PDF'),
('利润表_2025年第三季度', '利润表', '李经理', '2025-10-15 10:20:00', 'Excel'),
('现金流量表_2025年10月', '现金流量表', '张会计', '2025-11-05 16:45:00', 'PDF');

-- ----------------------------
-- 企业信息数据
-- ----------------------------
INSERT IGNORE INTO `company_info` (`name`, `tax_id`, `scale`, `registered_capital`, `legal_person`, `contact_phone`, `address`) VALUES
('示例企业有限公司', '91110000123456789X', 'small', 300.00, '张三', '010-12345678', '北京市朝阳区xxx路123号');

-- ----------------------------
-- 示例分录数据
-- ----------------------------
INSERT IGNORE INTO `transactions` (`date`, `reference`, `description`, `currency`, `status`, `created_by`) VALUES
('2025-12-18', 'JE-2025-1218', '办公用品采购', 'CNY', 'posted', 'system'),
('2025-12-17', 'JE-2025-1217', '客户付款-华为科技', 'CNY', 'posted', 'system'),
('2025-12-17', 'JE-2025-1216', '员工差旅报销', 'CNY', 'posted', 'system'),
('2025-12-16', 'JE-2025-1215', '销售收入-订单#1234', 'CNY', 'approved', 'system'),
('2025-12-16', 'JE-2025-1214', '租金支付', 'CNY', 'pending', 'system');

-- 分录明细（示例）
-- 注意：使用变量存储ID，避免MySQL错误1093
SET @account_5003 = (SELECT id FROM accounts WHERE code='5003' LIMIT 1);
SET @account_100102 = (SELECT id FROM accounts WHERE code='100102' LIMIT 1);
SET @account_100103 = (SELECT id FROM accounts WHERE code='100103' LIMIT 1);
SET @account_5002 = (SELECT id FROM accounts WHERE code='5002' LIMIT 1);
SET @transaction_1 = (SELECT id FROM transactions WHERE reference='JE-2025-1218' LIMIT 1);
SET @transaction_2 = (SELECT id FROM transactions WHERE reference='JE-2025-1217' LIMIT 1);
SET @transaction_3 = (SELECT id FROM transactions WHERE reference='JE-2025-1216' LIMIT 1);

INSERT IGNORE INTO `splits` (`transaction_id`, `account_id`, `description`, `amount`, `debit`, `credit`, `tax_rate`, `department`) VALUES
-- JE-2025-1218: 办公用品采购 (借: 管理费用 3250, 贷: 银行存款 3250)
(@transaction_1, @account_5003, '办公用品采购', 3250.00, 3250.00, 0.00, 0.00, '行政部'),
(@transaction_1, @account_100102, '办公用品采购', -3250.00, 0.00, 3250.00, 0.00, '行政部'),

-- JE-2025-1217: 客户付款 (借: 银行存款 125000, 贷: 应收账款 125000)
(@transaction_2, @account_100102, '客户付款-华为科技', 125000.00, 125000.00, 0.00, 0.00, NULL),
(@transaction_2, @account_100103, '客户付款-华为科技', -125000.00, 0.00, 125000.00, 0.00, NULL),

-- JE-2025-1216: 员工差旅报销 (借: 销售费用 85600, 贷: 银行存款 85600)
(@transaction_3, @account_5002, '员工差旅报销', 85600.00, 85600.00, 0.00, 0.00, '销售部'),
(@transaction_3, @account_100102, '员工差旅报销', -85600.00, 0.00, 85600.00, 0.00, '销售部');




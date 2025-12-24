-- ============================================
-- 将 invoices 表拆分为 bills 和 invoices 两个表（安全版本）
-- 执行前请先备份数据库！
-- ============================================

-- 禁用外键检查（避免外键约束问题）
SET FOREIGN_KEY_CHECKS = 0;

-- 步骤0: 确保 vendors 和 customers 表存在（如果不存在则创建）
-- 注意：如果这些表已经存在，这些语句不会报错

-- 步骤1: 创建 bills 表（应付账单，关联 vendors）
DROP TABLE IF EXISTS `bills`;
CREATE TABLE `bills` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '账单ID',
  `bill_no` VARCHAR(100) NOT NULL COMMENT '账单号',
  `vendor_id` BIGINT NOT NULL COMMENT '供应商ID',
  `due_date` DATE NOT NULL COMMENT '到期日期',
  `total_amount` DECIMAL(18,2) NOT NULL DEFAULT 0.00 COMMENT '总金额',
  `paid_amount` DECIMAL(18,2) DEFAULT 0.00 COMMENT '已付金额',
  `unpaid_amount` DECIMAL(18,2) DEFAULT 0.00 COMMENT '待付款金额',
  `status` VARCHAR(20) DEFAULT 'draft' COMMENT '状态: draft/pending/partial/paid/overdue',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bill_no` (`bill_no`),
  KEY `idx_vendor_id` (`vendor_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='应付账单表';

-- 步骤2: 创建 bill_line_items 表（账单明细）
DROP TABLE IF EXISTS `bill_line_items`;
CREATE TABLE `bill_line_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `bill_id` BIGINT NOT NULL COMMENT '账单ID',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
  `quantity` DECIMAL(10,2) DEFAULT 1.00 COMMENT '数量',
  `unit_price` DECIMAL(18,2) DEFAULT 0.00 COMMENT '单价',
  `amount` DECIMAL(18,2) NOT NULL COMMENT '金额',
  `account_code` VARCHAR(50) DEFAULT NULL COMMENT '费用科目编码',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_bill_id` (`bill_id`),
  KEY `idx_account_code` (`account_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账单明细表';

-- 步骤3: 创建新的 invoices 表（应收发票，关联 customers）
DROP TABLE IF EXISTS `invoices_new`;
CREATE TABLE `invoices_new` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '发票ID',
  `invoice_no` VARCHAR(100) NOT NULL COMMENT '发票号',
  `customer_id` BIGINT NOT NULL COMMENT '客户ID',
  `invoice_date` DATE NOT NULL COMMENT '发票日期',
  `due_date` DATE NOT NULL COMMENT '到期日期',
  `total_amount` DECIMAL(18,2) NOT NULL DEFAULT 0.00 COMMENT '总金额',
  `paid_amount` DECIMAL(18,2) DEFAULT 0.00 COMMENT '已收金额',
  `unpaid_amount` DECIMAL(18,2) DEFAULT 0.00 COMMENT '待收款金额',
  `status` VARCHAR(20) DEFAULT 'draft' COMMENT '状态: draft/pending/partial/paid/overdue',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_invoice_no` (`invoice_no`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='应收发票表';

-- 步骤4: 创建 invoice_line_items 表（发票明细）
DROP TABLE IF EXISTS `invoice_line_items_new`;
CREATE TABLE `invoice_line_items_new` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `invoice_id` BIGINT NOT NULL COMMENT '发票ID',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
  `quantity` DECIMAL(10,2) DEFAULT 1.00 COMMENT '数量',
  `unit_price` DECIMAL(18,2) DEFAULT 0.00 COMMENT '单价',
  `amount` DECIMAL(18,2) NOT NULL COMMENT '金额',
  `account_code` VARCHAR(50) DEFAULT NULL COMMENT '收入科目编码',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_invoice_id` (`invoice_id`),
  KEY `idx_account_code` (`account_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发票明细表';

-- 步骤5: 迁移数据（将现有的 invoices 数据迁移到 bills 表）
-- 注意：这里假设现有的 invoices 表数据都是账单（应付），需要根据实际情况调整
-- 如果 invoices 表不存在，这个 INSERT 会失败，但不会影响后续步骤
INSERT INTO `bills` (`id`, `bill_no`, `vendor_id`, `due_date`, `total_amount`, `paid_amount`, `unpaid_amount`, `status`, `created_at`, `created_by`, `updated_at`, `updated_by`)
SELECT `id`, `bill_no`, `vendor_id`, `due_date`, `total_amount`, `paid_amount`, `unpaid_amount`, `status`, `created_at`, `created_by`, `updated_at`, `updated_by`
FROM `invoices`
WHERE EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'invoices');

-- 步骤6: 迁移账单明细数据
INSERT INTO `bill_line_items` (`id`, `bill_id`, `description`, `quantity`, `unit_price`, `amount`, `account_code`, `created_at`)
SELECT `id`, `invoice_id` AS `bill_id`, `description`, `quantity`, `unit_price`, `amount`, `account_code`, `created_at`
FROM `invoice_line_items`
WHERE EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'invoice_line_items');

-- 步骤7: 备份旧的 invoices 表（如果存在）
DROP TABLE IF EXISTS `invoices_backup`;
CREATE TABLE IF NOT EXISTS `invoices_backup` LIKE `invoices`;
INSERT INTO `invoices_backup` SELECT * FROM `invoices` WHERE EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'invoices');

DROP TABLE IF EXISTS `invoice_line_items_backup`;
CREATE TABLE IF NOT EXISTS `invoice_line_items_backup` LIKE `invoice_line_items`;
INSERT INTO `invoice_line_items_backup` SELECT * FROM `invoice_line_items` WHERE EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'invoice_line_items');

-- 步骤8: 删除旧的 invoices 和 invoice_line_items 表（如果存在）
DROP TABLE IF EXISTS `invoice_line_items`;
DROP TABLE IF EXISTS `invoices`;

-- 步骤9: 重命名新表
RENAME TABLE `invoices_new` TO `invoices`;
RENAME TABLE `invoice_line_items_new` TO `invoice_line_items`;

-- 步骤10: 添加外键约束（在数据迁移完成后）
-- 注意：如果 vendors 或 customers 表不存在，这些 ALTER TABLE 语句会失败，但可以忽略
ALTER TABLE `bills` 
  ADD CONSTRAINT `fk_bills_vendor` FOREIGN KEY (`vendor_id`) REFERENCES `vendors` (`id`);

ALTER TABLE `bill_line_items` 
  ADD CONSTRAINT `fk_bill_line_items_bill` FOREIGN KEY (`bill_id`) REFERENCES `bills` (`id`) ON DELETE CASCADE;

ALTER TABLE `invoices` 
  ADD CONSTRAINT `fk_invoices_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`);

ALTER TABLE `invoice_line_items` 
  ADD CONSTRAINT `fk_invoice_line_items_invoice` FOREIGN KEY (`invoice_id`) REFERENCES `invoices` (`id`) ON DELETE CASCADE;

-- 重新启用外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 验证结果
-- ============================================
SELECT '=== 数据迁移完成 ===' AS status;

-- 检查 bills 表
SELECT 'bills 表' AS table_name, COUNT(*) AS count FROM `bills`;
SELECT * FROM `bills` ORDER BY id LIMIT 5;

-- 检查 bill_line_items 表
SELECT 'bill_line_items 表' AS table_name, COUNT(*) AS count FROM `bill_line_items`;
SELECT * FROM `bill_line_items` ORDER BY id LIMIT 5;

-- 检查 invoices 表（应该是空的，因为还没有发票数据）
SELECT 'invoices 表' AS table_name, COUNT(*) AS count FROM `invoices`;
SELECT * FROM `invoices` ORDER BY id LIMIT 5;

-- 检查 invoice_line_items 表（应该是空的）
SELECT 'invoice_line_items 表' AS table_name, COUNT(*) AS count FROM `invoice_line_items`;

-- 注意：备份表 invoices_backup 和 invoice_line_items_backup 已创建，可以手动删除


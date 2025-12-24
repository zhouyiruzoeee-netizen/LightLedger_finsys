-- 财务管理系统数据库表结构
-- 数据库: fin_sys
-- 字符集: utf8mb4

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（加密）',
  `name` VARCHAR(100) NOT NULL COMMENT '姓名',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `role` VARCHAR(50) DEFAULT 'user' COMMENT '角色',
  `status` VARCHAR(20) DEFAULT 'active' COMMENT '状态: active/inactive',
  `last_login` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 会计科目表
-- ----------------------------
DROP TABLE IF EXISTS `accounts`;
CREATE TABLE `accounts` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '科目ID',
  `code` VARCHAR(50) NOT NULL COMMENT '科目编码',
  `name` VARCHAR(200) NOT NULL COMMENT '科目名称',
  `type` VARCHAR(50) NOT NULL COMMENT '科目类型: asset/liability/equity/income/expense',
  `parent_id` BIGINT DEFAULT NULL COMMENT '上级科目ID',
  `level` INT DEFAULT 1 COMMENT '科目层级',
  `currency` VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
  `status` VARCHAR(20) DEFAULT 'active' COMMENT '状态: active/inactive',
  -- 注意：balance 列已删除，余额从 splits 表动态计算
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会计科目表';

-- ----------------------------
-- 分录表（交易主表）
-- ----------------------------
DROP TABLE IF EXISTS `transactions`;
CREATE TABLE `transactions` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '交易ID',
  `date` DATE NOT NULL COMMENT '交易日期',
  `reference` VARCHAR(100) NOT NULL COMMENT '参考号',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '摘要',
  `currency` VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
  `status` VARCHAR(20) DEFAULT 'draft' COMMENT '状态: draft/pending/posted',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_reference` (`reference`),
  KEY `idx_date` (`date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分录表（交易主表）';

-- ----------------------------
-- 分录明细表（借贷分录）
-- ----------------------------
DROP TABLE IF EXISTS `splits`;
CREATE TABLE `splits` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分录明细ID',
  `transaction_id` BIGINT NOT NULL COMMENT '交易ID',
  `account_id` BIGINT NOT NULL COMMENT '科目ID',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '摘要',
  `amount` DECIMAL(18,2) NOT NULL COMMENT '金额（正数为借方，负数为贷方）',
  `debit` DECIMAL(18,2) DEFAULT 0.00 COMMENT '借方金额',
  `credit` DECIMAL(18,2) DEFAULT 0.00 COMMENT '贷方金额',
  `tax_rate` DECIMAL(5,2) DEFAULT 0.00 COMMENT '税率',
  `department` VARCHAR(100) DEFAULT NULL COMMENT '部门',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  PRIMARY KEY (`id`),
  KEY `idx_transaction_id` (`transaction_id`),
  KEY `idx_account_id` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分录明细表（借贷分录）';

-- ----------------------------
-- 供应商表
-- ----------------------------
DROP TABLE IF EXISTS `vendors`;
CREATE TABLE `vendors` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '供应商ID',
  `code` VARCHAR(50) NOT NULL COMMENT '供应商编号',
  `name` VARCHAR(200) NOT NULL COMMENT '供应商名称',
  `contact_person` VARCHAR(100) DEFAULT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(50) DEFAULT NULL COMMENT '联系电话',
  `contact_email` VARCHAR(100) DEFAULT NULL COMMENT '电子邮箱',
  `payment_terms` VARCHAR(100) DEFAULT NULL COMMENT '付款方式',
  `status` VARCHAR(20) DEFAULT 'active' COMMENT '状态: active/inactive',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- ----------------------------
-- 账单表
-- ----------------------------
DROP TABLE IF EXISTS `invoices`;
CREATE TABLE `invoices` (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账单表';

-- ----------------------------
-- 账单明细表
-- ----------------------------
DROP TABLE IF EXISTS `invoice_line_items`;
CREATE TABLE `invoice_line_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `invoice_id` BIGINT NOT NULL COMMENT '账单ID',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
  `quantity` DECIMAL(10,2) DEFAULT 1.00 COMMENT '数量',
  `unit_price` DECIMAL(18,2) DEFAULT 0.00 COMMENT '单价',
  `amount` DECIMAL(18,2) NOT NULL COMMENT '金额',
  `account_code` VARCHAR(50) DEFAULT NULL COMMENT '收入科目编码（用于发票）或费用科目编码（用于账单）',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_invoice_id` (`invoice_id`),
  KEY `idx_account_code` (`account_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账单明细表';

-- ----------------------------
-- 客户表（应收）
-- ----------------------------
DROP TABLE IF EXISTS `customers`;
CREATE TABLE `customers` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '客户ID',
  `code` VARCHAR(50) NOT NULL COMMENT '客户编号',
  `name` VARCHAR(200) NOT NULL COMMENT '客户名称',
  `contact_person` VARCHAR(100) DEFAULT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(50) DEFAULT NULL COMMENT '联系电话',
  `contact_email` VARCHAR(100) DEFAULT NULL COMMENT '电子邮箱',
  `payment_terms` VARCHAR(100) DEFAULT NULL COMMENT '付款条款',
  `status` VARCHAR(20) DEFAULT 'active' COMMENT '状态: active/inactive',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表（应收）';

-- ----------------------------
-- 费用报销表
-- ----------------------------
DROP TABLE IF EXISTS `expense_claims`;
CREATE TABLE `expense_claims` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '报销ID',
  `claim_no` VARCHAR(100) NOT NULL COMMENT '报销单号',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `employee` VARCHAR(100) NOT NULL COMMENT '员工',
  `department` VARCHAR(100) DEFAULT NULL COMMENT '部门',
  `date` DATE NOT NULL COMMENT '日期',
  `amount` DECIMAL(18,2) NOT NULL COMMENT '金额',
  `status` VARCHAR(20) DEFAULT 'draft' COMMENT '状态: draft/pending/approved/rejected',
  `approver` VARCHAR(100) DEFAULT NULL COMMENT '审批人',
  `approval_date` DATETIME DEFAULT NULL COMMENT '审批日期',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_claim_no` (`claim_no`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='费用报销表';

-- ----------------------------
-- 报表表
-- ----------------------------
DROP TABLE IF EXISTS `reports`;
CREATE TABLE `reports` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '报表ID',
  `name` VARCHAR(200) NOT NULL COMMENT '报表名称',
  `type` VARCHAR(100) NOT NULL COMMENT '报表类型',
  `creator` VARCHAR(100) DEFAULT NULL COMMENT '生成人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
  `format` VARCHAR(20) DEFAULT 'PDF' COMMENT '格式: PDF/Excel',
  `file_path` VARCHAR(500) DEFAULT NULL COMMENT '文件路径',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  PRIMARY KEY (`id`),
  KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报表表';

-- ----------------------------
-- 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS `audit_log`;
CREATE TABLE `audit_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
  `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
  `action` VARCHAR(100) NOT NULL COMMENT '操作类型',
  `module` VARCHAR(100) DEFAULT NULL COMMENT '模块',
  `entity_type` VARCHAR(100) DEFAULT NULL COMMENT '实体类型',
  `entity_id` BIGINT DEFAULT NULL COMMENT '实体ID',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_action` (`action`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ----------------------------
-- 企业信息表
-- ----------------------------
DROP TABLE IF EXISTS `company_info`;
CREATE TABLE `company_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` VARCHAR(200) NOT NULL COMMENT '企业名称',
  `tax_id` VARCHAR(100) DEFAULT NULL COMMENT '统一社会信用代码',
  `scale` VARCHAR(50) DEFAULT NULL COMMENT '企业规模',
  `registered_capital` DECIMAL(18,2) DEFAULT NULL COMMENT '注册资金（万元）',
  `legal_person` VARCHAR(100) DEFAULT NULL COMMENT '法定代表人',
  `contact_phone` VARCHAR(50) DEFAULT NULL COMMENT '联系电话',
  `address` VARCHAR(500) DEFAULT NULL COMMENT '企业地址',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业信息表';

-- ----------------------------
-- 付款表
-- ----------------------------
DROP TABLE IF EXISTS `payments`;
CREATE TABLE `payments` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '付款ID',
  `invoice_id` BIGINT NOT NULL COMMENT '账单ID',
  `payment_date` DATE NOT NULL COMMENT '付款日期',
  `payment_method` VARCHAR(50) DEFAULT 'bank_transfer' COMMENT '付款方式: bank_transfer/cash/check',
  `account_id` BIGINT DEFAULT NULL COMMENT '付款账户ID',
  `amount` DECIMAL(18,2) NOT NULL COMMENT '付款金额',
  `status` VARCHAR(20) DEFAULT 'completed' COMMENT '状态: completed/pending/cancelled',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  PRIMARY KEY (`id`),
  KEY `idx_invoice_id` (`invoice_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='付款表';

-- ----------------------------
-- 对账记录表
-- ----------------------------
DROP TABLE IF EXISTS `account_reconciliations`;
CREATE TABLE `account_reconciliations` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '对账ID',
  `account_id` BIGINT NOT NULL COMMENT '科目ID',
  `reconcile_date` DATE NOT NULL COMMENT '对账日期',
  `beginning_balance` DECIMAL(18,2) NOT NULL DEFAULT 0.00 COMMENT '期初余额（上一次对账的期末余额）',
  `ending_balance` DECIMAL(18,2) NOT NULL DEFAULT 0.00 COMMENT '期末余额（用户输入的）',
  `calculated_balance` DECIMAL(18,2) NOT NULL DEFAULT 0.00 COMMENT '计算余额（期初余额+已选交易发生额）',
  `difference` DECIMAL(18,2) NOT NULL DEFAULT 0.00 COMMENT '差额',
  `status` VARCHAR(20) DEFAULT 'draft' COMMENT '状态: draft/confirmed',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_account_id` (`account_id`),
  KEY `idx_reconcile_date` (`reconcile_date`),
  KEY `idx_account_date` (`account_id`, `reconcile_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账记录表';

-- ----------------------------
-- 对账交易明细表
-- ----------------------------
DROP TABLE IF EXISTS `reconciliation_transactions`;
CREATE TABLE `reconciliation_transactions` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `reconciliation_id` BIGINT NOT NULL COMMENT '对账ID',
  `transaction_id` BIGINT NOT NULL COMMENT '交易ID',
  `split_id` BIGINT NOT NULL COMMENT '分录明细ID',
  `selected` TINYINT(1) DEFAULT 0 COMMENT '是否选中',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_reconciliation_id` (`reconciliation_id`),
  KEY `idx_transaction_id` (`transaction_id`),
  KEY `idx_split_id` (`split_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账交易明细表';

SET FOREIGN_KEY_CHECKS = 1;




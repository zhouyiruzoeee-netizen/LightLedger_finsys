-- 迁移脚本：创建对账相关表
-- 执行日期：2025-01-XX
-- 说明：创建对账记录表和对账交易明细表

-- 对账记录表
CREATE TABLE IF NOT EXISTS `account_reconciliations` (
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

-- 对账交易明细表
CREATE TABLE IF NOT EXISTS `reconciliation_transactions` (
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


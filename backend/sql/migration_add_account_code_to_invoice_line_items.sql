-- 迁移脚本：为 invoice_line_items 表添加 account_code 字段
-- 执行日期：2025-01-XX
-- 说明：为发票明细和账单明细添加科目编码字段

-- 检查字段是否存在，如果不存在则添加
SET @dbname = DATABASE();
SET @tablename = 'invoice_line_items';
SET @columnname = 'account_code';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (TABLE_SCHEMA = @dbname)
      AND (TABLE_NAME = @tablename)
      AND (COLUMN_NAME = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' VARCHAR(50) DEFAULT NULL COMMENT ''收入科目编码（用于发票）或费用科目编码（用于账单）'' AFTER `amount`, ADD KEY `idx_account_code` (`account_code`)')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 或者直接执行（如果上面的动态SQL不工作）：
-- ALTER TABLE `invoice_line_items` 
-- ADD COLUMN `account_code` VARCHAR(50) DEFAULT NULL COMMENT '收入科目编码（用于发票）或费用科目编码（用于账单）' AFTER `amount`,
-- ADD KEY `idx_account_code` (`account_code`);


-- 简单迁移脚本：为 invoice_line_items 表添加 account_code 字段
-- 如果字段已存在会报错，可以忽略

ALTER TABLE `invoice_line_items` 
ADD COLUMN `account_code` VARCHAR(50) DEFAULT NULL COMMENT '收入科目编码（用于发票）或费用科目编码（用于账单）' AFTER `amount`,
ADD KEY `idx_account_code` (`account_code`);


-- 验证 account_code 字段和索引的SQL

-- 1. 检查字段是否存在
SELECT 
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'invoice_line_items'
  AND COLUMN_NAME = 'account_code';

-- 2. 检查索引是否存在
SHOW INDEX FROM invoice_line_items WHERE Key_name = 'idx_account_code';

-- 3. 如果字段存在但索引不存在，可以单独添加索引（如果索引不存在才执行）
-- 注意：如果索引已存在会报错，可以忽略
CREATE INDEX `idx_account_code` ON `invoice_line_items` (`account_code`);


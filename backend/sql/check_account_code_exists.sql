-- 检查 account_code 字段是否存在的查询语句

-- 方法1：查看表结构
DESCRIBE invoice_line_items;

-- 方法2：查看字段信息
SHOW COLUMNS FROM invoice_line_items LIKE 'account_code';

-- 方法3：查询字段详细信息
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


-- 修复 MySQL sql_mode 问题
-- 如果遇到 GROUP BY 相关错误，可以临时修改 sql_mode

-- 方法1：查看当前 sql_mode
-- SELECT @@sql_mode;

-- 方法2：临时修改 sql_mode（仅当前会话）
-- SET SESSION sql_mode = 'STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- 方法3：永久修改 sql_mode（需要重启MySQL）
-- 编辑 MySQL 配置文件 my.cnf 或 my.ini，在 [mysqld] 部分添加：
-- sql_mode = STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION

-- 注意：如果使用 only_full_group_by，需要确保所有 GROUP BY 查询都符合规范


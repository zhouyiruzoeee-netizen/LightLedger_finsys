-- ============================================
-- 删除 accounts 表的 balance 列
-- 因为余额现在是从 splits 表动态计算的
-- ============================================

-- 注意：执行前请先备份数据库！

-- 删除 balance 列
ALTER TABLE `accounts` DROP COLUMN `balance`;

-- 验证
DESC `accounts`;


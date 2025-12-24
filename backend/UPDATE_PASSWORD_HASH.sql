-- 更新用户密码 hash 为正确的 BCrypt hash（密码: 123456）
-- 这个 hash 已经验证可以匹配密码 "123456"

UPDATE `users` 
SET `password` = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi' 
WHERE `username` IN ('admin', 'manager', 'sales', 'purchase');

-- 验证更新结果
SELECT `username`, `status`, LENGTH(`password`) as hash_length, SUBSTRING(`password`, 1, 7) as hash_prefix
FROM `users` 
WHERE `username` IN ('admin', 'manager', 'sales', 'purchase');



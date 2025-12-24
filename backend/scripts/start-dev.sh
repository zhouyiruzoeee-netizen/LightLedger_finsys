#!/bin/bash

# 财务管理系统后端启动脚本（Linux/Mac）

echo "=========================================="
echo "财务管理系统后端启动脚本"
echo "=========================================="

# 检查Java环境
if ! command -v java &> /dev/null; then
    echo "错误: 未找到Java，请先安装JDK 17+"
    exit 1
fi

# 检查Maven环境
if ! command -v mvn &> /dev/null; then
    echo "错误: 未找到Maven，请先安装Maven 3.6+"
    exit 1
fi

# 检查MySQL连接
echo "检查MySQL连接..."
mysql -uroot -proot -e "SELECT 1" &> /dev/null
if [ $? -ne 0 ]; then
    echo "警告: MySQL连接失败，请检查数据库配置"
    echo "提示: 默认配置为 root/root，可在 application.yml 中修改"
fi

# 进入后端目录
cd "$(dirname "$0")/.." || exit 1

echo "开始启动后端服务..."
echo ""

# 启动Spring Boot应用
mvn spring-boot:run






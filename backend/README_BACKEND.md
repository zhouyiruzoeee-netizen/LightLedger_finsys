# 财务管理系统后端文档

## 项目概述

基于 Spring Boot 3 + MyBatis-Flex + MySQL 的财务管理系统后端服务。

## 技术栈

- **Java**: 17
- **Spring Boot**: 3.2.0
- **MyBatis-Flex**: 1.8.7
- **MySQL**: 8.0+
- **Spring Security**: JWT认证
- **Swagger/OpenAPI**: API文档

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis (可选)

### 2. 数据库初始化

#### 2.1 创建数据库

```sql
CREATE DATABASE fin_sys CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### 2.2 执行建表脚本

```bash
mysql -uroot -proot fin_sys < backend/sql/schema.sql
```

#### 2.3 导入初始化数据

```bash
mysql -uroot -proot fin_sys < backend/sql/seed.sql
```

### 3. 配置数据库连接

编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/fin_sys?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root  # 修改为你的MySQL密码
```

### 4. 启动后端服务

```bash
cd backend
mvn spring-boot:run
```

或者使用IDE直接运行 `FinSystemApplication.java`

### 5. 访问API文档

启动成功后，访问：
- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/v3/api-docs

## 默认账号密码

- 用户名: `admin`
- 密码: `123456`

## API接口说明

### 认证接口

- `POST /api/auth/login` - 用户登录
- `GET /api/auth/me` - 获取当前用户信息

### 仪表盘

- `GET /api/dashboard/summary` - 获取仪表盘统计数据

### 总账模块

- `GET /api/gl/accounts/tree` - 获取科目树形列表
- `GET /api/gl/accounts/flat` - 获取科目扁平列表
- `POST /api/gl/accounts` - 创建科目
- `PUT /api/gl/accounts/{id}` - 更新科目
- `DELETE /api/gl/accounts/{id}` - 删除科目

- `POST /api/gl/journals` - 创建分录
- `GET /api/gl/journals` - 获取分录列表

- `GET /api/gl/postings/pending` - 获取待过账交易
- `GET /api/gl/postings/posted` - 获取已过账交易
- `POST /api/gl/postings/batch-post` - 批量过账

### 应付模块

- `GET /api/ap/vendors` - 获取供应商列表
- `POST /api/ap/vendors` - 创建供应商
- `PUT /api/ap/vendors/{id}` - 更新供应商
- `DELETE /api/ap/vendors/{id}` - 删除供应商

- `GET /api/ap/bills` - 获取账单列表

### 应收模块

- `GET /api/ar/customers` - 获取客户列表

### 费用模块

- `GET /api/expense/claims` - 获取报销列表

### 报表模块

- `GET /api/reports` - 获取报表列表

### 设置模块

- `GET /api/settings/company` - 获取企业信息
- `PUT /api/settings/company` - 更新企业信息
- `GET /api/settings/users` - 获取用户列表

## 统一返回格式

所有接口统一返回格式：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

分页接口返回格式：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [],
    "total": 0,
    "page": 1,
    "pageSize": 10
  }
}
```

## 前端联调

### 1. 配置前端代理

前端 `vite.config.ts` 已配置代理：

```typescript
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true,
    rewrite: (path) => path.replace(/^\/api/, ''),
  },
}
```

### 2. 启动前端

```bash
cd finsys_ui
npm install  # 或 pnpm install
npm run dev  # 或 pnpm dev
```

前端默认运行在 http://localhost:3000

### 3. 修改前端API基础地址（如需要）

编辑 `finsys_ui/src/utils/request.ts`：

```typescript
const instance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
  // ...
});
```

## 数据库表结构

主要表：

- `users` - 用户表
- `accounts` - 会计科目表
- `transactions` - 分录表（交易主表）
- `splits` - 分录明细表（借贷分录）
- `customers` - 供应商表
- `invoices` - 账单表
- `ar_customers` - 客户表（应收）
- `expense_claims` - 费用报销表
- `reports` - 报表表
- `company_info` - 企业信息表
- `audit_log` - 操作日志表

详细表结构见 `backend/sql/schema.sql`

## 业务规则

### 借贷平衡校验

创建分录时，系统会校验：
- 至少需要2条分录
- 借方合计必须等于贷方合计
- 不平衡时返回业务错误

### 删除限制

- **科目删除**: 科目被引用或存在子科目时不可删除
- **供应商删除**: 存在未结清账单时不可删除

## 偏差清单

如为适配前端对文档命名或字段做了任何扩展/删减/调整，请查看：

[偏差清单文档](./DEVIATIONS.md)

## 常见问题

### 1. 数据库连接失败

检查：
- MySQL服务是否启动
- 数据库名称、用户名、密码是否正确
- 数据库是否已创建

### 2. 端口被占用

修改 `application.yml` 中的 `server.port`

### 3. JWT Token过期

默认Token有效期为24小时，可在 `application.yml` 中配置 `jwt.expiration`

## 开发规范

- Controller层：处理HTTP请求，参数校验
- Service层：业务逻辑处理
- Mapper层：数据库操作
- Entity层：实体类，对应数据库表
- DTO层：数据传输对象，用于前后端交互

## 许可证

MIT License






# 数据库变更记录

## 变更清单

### 1. 付款表（payments）- 新增表

**变更原因**：需要记录付款信息，关联账单并更新账单状态

**变更内容**：
- 新增 `payments` 表
- 字段：id, invoice_id, payment_date, payment_method, account_id, amount, status, created_at, created_by

**SQL位置**：`backend/sql/schema.sql` 第256-270行

**影响**：
- 付款后需要更新 invoices 表的 paid_amount 和 unpaid_amount
- 需要更新 invoices 表的 status（partial/paid）

**是否建议回归**：否，这是核心业务功能

---

### 2. 用户表（users）- 角色字段值更新

**变更原因**：Security配置使用ACCOUNTANT/MANAGER/SALES/PURCHASE，需要与数据库一致

**变更内容**：
- 更新 `users.role` 字段的值：
  - '会计' → 'ACCOUNTANT'
  - '财务经理' → 'MANAGER'
  - 新增 'SALES' 和 'PURCHASE' 角色用户

**SQL位置**：`backend/sql/seed.sql` 第9-12行

**影响**：
- 登录后JWT token包含role，用于权限控制
- 前端菜单根据role动态显示

**是否建议回归**：否，这是权限系统的基础

---


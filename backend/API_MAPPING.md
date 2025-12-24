# 接口对照表（Frontend-Backend API Mapping）

本文档记录前端页面与后端API的对应关系，以及字段映射情况。

## 字段来源标注说明
- 【前端字段】：前端代码中实际使用的字段名
- 【文档字段】：文档设计中规定的字段名
- 【为适配前端新增】：为适配前端需求而新增的字段

---

## 1. 认证模块 (Auth)

### 1.1 登录
- **前端页面**: `src/views/Login.vue`
- **API**: `POST /api/auth/login`
- **请求体**:
  ```json
  {
    "username": "string",  // 【前端字段】
    "password": "string"   // 【前端字段】
  }
  ```
- **响应体**:
  ```json
  {
    "code": 200,
    "message": "success",
    "data": {
      "token": "string",   // 【前端字段】
      "userInfo": {        // 【前端字段】
        "id": "string",    // 【前端字段】
        "name": "string",  // 【前端字段】
        "email": "string", // 【前端字段】
        "role": "string"   // 【前端字段】
      }
    }
  }
  ```

### 1.2 获取当前用户信息
- **前端页面**: `src/stores/user.ts`
- **API**: `GET /api/auth/me`
- **响应体**:
  ```json
  {
    "code": 200,
    "message": "success",
    "data": {
      "id": "string",
      "name": "string",
      "email": "string",
      "role": "string"
    }
  }
  ```

---

## 2. 仪表盘模块 (Dashboard)

### 2.1 获取仪表盘统计数据
- **前端页面**: `src/views/Dashboard.vue`
- **API**: `GET /api/dashboard/summary`
- **响应体**:
  ```json
  {
    "code": 200,
    "message": "success",
    "data": {
      "revenue": 1245680,           // 【前端字段】本期收入
      "revenueChange": 12.5,         // 【前端字段】收入变化百分比
      "cost": 742350,                // 【前端字段】本期成本
      "costChange": 8.3,             // 【前端字段】成本变化百分比
      "profit": 316910,              // 【前端字段】净利润
      "profitChange": 18.7,          // 【前端字段】利润变化百分比
      "cashFlow": 2156780,           // 【前端字段】现金余额
      "cashFlowChange": 5.4,         // 【前端字段】现金流变化百分比
      "receivable": 523840,          // 【前端字段】应收余额
      "payable": 392150,             // 【前端字段】应付余额
      "pendingItems": 23             // 【前端字段】待处理事项数
    }
  }
  ```

---

## 3. 总账模块 (GL)

### 3.1 会计科目

#### 3.1.1 获取科目树形列表
- **前端页面**: `src/views/gl/Accounts.vue`
- **API**: `GET /api/gl/accounts/tree`
- **响应体**:
  ```json
  {
    "code": 200,
    "message": "success",
    "data": [
      {
        "id": "string",              // 【前端字段】
        "code": "string",            // 【前端字段】科目编码
        "name": "string",            // 【前端字段】科目名称
        "type": "string",            // 【前端字段】科目类型: asset/liability/equity/income/expense
        "parentId": "string",        // 【前端字段】上级科目ID（可选）
        "balance": 0,                // 【前端字段】当前余额
        "level": 1,                  // 【前端字段】科目层级
        "currency": "string",        // 【前端字段】币种
        "children": []               // 【前端字段】子科目列表
      }
    ]
  }
  ```

#### 3.1.2 获取科目列表（扁平化，用于下拉选择）
- **前端页面**: `src/views/gl/JournalEntry.vue`
- **API**: `GET /api/gl/accounts/flat`
- **响应体**: 同科目树形列表，但返回扁平数组

#### 3.1.3 创建/更新科目
- **API**: `POST /api/gl/accounts` (新增) / `PUT /api/gl/accounts/{id}` (更新)
- **请求体**:
  ```json
  {
    "code": "string",        // 【前端字段】科目编码
    "name": "string",        // 【前端字段】科目名称
    "type": "string",        // 【前端字段】科目类型
    "parentId": "string",    // 【前端字段】上级科目ID（可选）
    "currency": "string"     // 【前端字段】币种
  }
  ```

#### 3.1.4 删除科目
- **API**: `DELETE /api/gl/accounts/{id}`
- **业务规则**: 科目被引用时不可删除，返回明确错误信息

### 3.2 做分录 (Journal Entry)

#### 3.2.1 保存草稿/提交分录
- **前端页面**: `src/views/gl/JournalEntry.vue`
- **API**: `POST /api/gl/journals` (保存草稿) / `POST /api/gl/journals/{id}/submit` (提交)
- **请求体**:
  ```json
  {
    "date": "2025-12-18",            // 【前端字段】日期
    "reference": "JE-2025-1218",     // 【前端字段】参考号
    "currency": "CNY",               // 【前端字段】币种
    "description": "string",         // 【前端字段】摘要
    "items": [                       // 【前端字段】分录项列表
      {
        "accountId": "string",       // 【前端字段】科目ID
        "description": "string",     // 【前端字段】摘要
        "debit": 0,                  // 【前端字段】借方金额
        "credit": 0,                 // 【前端字段】贷方金额
        "taxRate": 0,                // 【前端字段】税率
        "department": "string"       // 【前端字段】部门（可选）
      }
    ],
    "status": "draft"                // 【前端字段】状态: draft/pending/posted
  }
  ```
- **业务规则**: 
  - 必须至少2条分录
  - 借方合计必须等于贷方合计（借贷平衡校验）
  - 不平衡时返回业务错误

#### 3.2.2 获取分录列表
- **API**: `GET /api/gl/journals?page=1&pageSize=10&status=draft`
- **响应体**: 分页格式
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

### 3.3 过账中心 (Posting)

#### 3.3.1 获取待过账交易列表
- **前端页面**: `src/views/gl/Posting.vue`
- **API**: `GET /api/gl/postings/pending`
- **响应体**:
  ```json
  {
    "code": 200,
    "message": "success",
    "data": [
      {
        "id": "string",
        "reference": "string",       // 【前端字段】单据号
        "type": "string",            // 【前端字段】类型: rent/purchase/sale/expense
        "date": "2025-12-16",        // 【前端字段】日期
        "description": "string",     // 【前端字段】描述
        "amount": -12000,            // 【前端字段】金额
        "balance": 2242380           // 【前端字段】余额
      }
    ]
  }
  ```

#### 3.3.2 获取已过账交易列表
- **API**: `GET /api/gl/postings/posted?page=1&pageSize=10`
- **响应体**: 分页格式，包含 `postedAt` 字段

#### 3.3.3 批量过账
- **API**: `POST /api/gl/postings/batch-post`
- **请求体**:
  ```json
  {
    "ids": ["string"]                // 【前端字段】交易ID列表
  }
  ```

### 3.4 对账 (Reconcile)
- **前端页面**: `src/views/gl/Reconcile.vue`
- **API**: `GET /api/gl/reconcile` (待实现)

---

## 4. 应付模块 (AP)

### 4.1 供应商管理

#### 4.1.1 获取供应商列表
- **前端页面**: `src/views/ap/Vendors.vue`
- **API**: `GET /api/ap/vendors?page=1&pageSize=10&keyword=&status=`
- **响应体**: 分页格式
  ```json
  {
    "code": 200,
    "message": "success",
    "data": {
      "list": [
        {
          "id": "string",
          "code": "string",          // 【前端字段】供应商编号
          "name": "string",          // 【前端字段】供应商名称
          "contactPerson": "string", // 【前端字段】联系人
          "contactPhone": "string",  // 【前端字段】联系电话
          "contactEmail": "string",  // 【前端字段】电子邮箱
          "paymentTerms": "string",  // 【前端字段】付款方式
          "unpaidAmount": 0,         // 【前端字段】应付余额
          "status": "active"         // 【前端字段】状态: active/inactive
        }
      ],
      "total": 0,
      "page": 1,
      "pageSize": 10
    }
  }
  ```

#### 4.1.2 创建/更新供应商
- **API**: `POST /api/ap/vendors` / `PUT /api/ap/vendors/{id}`
- **请求体**: 同响应体字段（除id和unpaidAmount）

#### 4.1.3 删除供应商
- **API**: `DELETE /api/ap/vendors/{id}`
- **业务规则**: 存在未结清账单时不可删除

### 4.2 账单管理

#### 4.2.1 获取账单列表
- **前端页面**: `src/views/ap/Bills.vue`
- **API**: `GET /api/ap/bills?page=1&pageSize=10&keyword=&status=`
- **响应体**: 分页格式
  ```json
  {
    "code": 200,
    "message": "success",
    "data": {
      "list": [
        {
          "id": "string",
          "billNo": "string",        // 【前端字段】账单号
          "vendorId": "string",      // 【前端字段】供应商ID
          "vendorName": "string",    // 【前端字段】供应商名称
          "dueDate": "2025-12-18",   // 【前端字段】到期日期
          "totalAmount": 125000,     // 【前端字段】总金额
          "paidAmount": 0,           // 【前端字段】已付金额
          "unpaidAmount": 125000,    // 【前端字段】待付款金额
          "status": "overdue"        // 【前端字段】状态: draft/pending/partial/paid/overdue
        }
      ],
      "total": 0,
      "page": 1,
      "pageSize": 10
    }
  }
  ```

### 4.3 付款处理
- **前端页面**: `src/views/ap/Payments.vue`
- **API**: `GET /api/ap/payments` (待实现)

---

## 5. 应收模块 (AR)

### 5.1 客户管理

#### 5.1.1 获取客户列表
- **前端页面**: `src/views/ar/Customers.vue`
- **API**: `GET /api/ar/customers?page=1&pageSize=10&keyword=&status=`
- **响应体**: 分页格式，字段同供应商（但为应收相关）

### 5.2 发票管理
- **前端页面**: `src/views/ar/Invoices.vue`
- **API**: `GET /api/ar/invoices` (待实现)

---

## 6. 费用模块 (Expense)

### 6.1 费用报销

#### 6.1.1 获取报销列表
- **前端页面**: `src/views/expense/Claims.vue`
- **API**: `GET /api/expense/claims?tab=my` (tab: my/approved/rejected)
- **响应体**:
  ```json
  {
    "code": 200,
    "message": "success",
    "data": [
      {
        "id": "string",
        "claimNo": "string",         // 【前端字段】报销单号
        "title": "string",           // 【前端字段】标题
        "employee": "string",        // 【前端字段】员工
        "department": "string",      // 【前端字段】部门
        "date": "2025-12-17",       // 【前端字段】日期
        "amount": 5680,              // 【前端字段】金额
        "status": "pending",         // 【前端字段】状态: draft/pending/approved/rejected
        "approver": "string",        // 【前端字段】审批人（可选）
        "approvalDate": "string"     // 【前端字段】审批日期（可选）
      }
    ]
  }
  ```

#### 6.1.2 创建/更新报销
- **API**: `POST /api/expense/claims` / `PUT /api/expense/claims/{id}`

#### 6.1.3 审批报销
- **API**: `POST /api/expense/claims/{id}/approve` (通过) / `POST /api/expense/claims/{id}/reject` (驳回)

---

## 7. 报表模块 (Reports)

### 7.1 获取报表列表
- **前端页面**: `src/views/reports/Index.vue`
- **API**: `GET /api/reports?page=1&pageSize=10`
- **响应体**: 分页格式
  ```json
  {
    "code": 200,
    "message": "success",
    "data": {
      "list": [
        {
          "id": "string",
          "name": "string",          // 【前端字段】报表名称
          "type": "string",          // 【前端字段】报表类型
          "creator": "string",       // 【前端字段】生成人
          "createTime": "string",    // 【前端字段】生成时间
          "format": "PDF"             // 【前端字段】格式: PDF/Excel
        }
      ],
      "total": 0,
      "page": 1,
      "pageSize": 10
    }
  }
  ```

---

## 8. 设置模块 (Settings)

### 8.1 获取企业信息
- **前端页面**: `src/views/settings/Index.vue`
- **API**: `GET /api/settings/company`
- **响应体**:
  ```json
  {
    "code": 200,
    "message": "success",
    "data": {
      "name": "string",              // 【前端字段】企业名称
      "taxId": "string",             // 【前端字段】统一社会信用代码
      "scale": "string",              // 【前端字段】企业规模
      "registeredCapital": 300,      // 【前端字段】注册资金（万元）
      "legalPerson": "string",       // 【前端字段】法定代表人
      "contactPhone": "string",       // 【前端字段】联系电话
      "address": "string"             // 【前端字段】企业地址
    }
  }
  ```

### 8.2 更新企业信息
- **API**: `PUT /api/settings/company`
- **请求体**: 同响应体

### 8.3 获取用户列表
- **API**: `GET /api/settings/users`
- **响应体**:
  ```json
  {
    "code": 200,
    "message": "success",
    "data": [
      {
        "id": "string",
        "name": "string",            // 【前端字段】姓名
        "email": "string",            // 【前端字段】邮箱
        "role": "string",            // 【前端字段】角色
        "status": "active",           // 【前端字段】状态: active/inactive
        "lastLogin": "string"         // 【前端字段】最后登录时间
      }
    ]
  }
  ```

---

## 统一返回格式

所有接口统一使用以下格式：

```json
{
  "code": 200,        // 200或0表示成功，其他表示失败
  "message": "success",
  "data": {}          // 实际数据
}
```

分页接口的data格式：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [],       // 数据列表
    "total": 0,       // 总记录数
    "page": 1,        // 当前页码
    "pageSize": 10    // 每页数量
  }
}
```

---

## 注意事项

1. 所有金额字段统一使用 `BigDecimal` 类型，前端传递和接收均为数字
2. 日期字段统一使用 `yyyy-MM-dd` 格式
3. 时间字段统一使用 `yyyy-MM-dd HH:mm` 格式
4. 状态字段使用枚举值，前端已定义的类型需保持一致
5. 分页参数：`page` 从1开始，`pageSize` 默认10






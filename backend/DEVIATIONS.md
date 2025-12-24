# 偏差清单（Front-end Fit Deviations）

本文档记录为适配前端需求而对"文档命名体系"所做的例外处理。

---

## 1. 数据库表命名

### 1.1 供应商表使用 `customers` 而非 `vendors`

**变更对象**: 表名 `customers`

**变更原因**: 
- 前端代码中使用 `customers` 作为供应商表名
- 为保持前后端一致性，使用 `customers` 作为供应商表

**变更前后对比**:
- 变更前: `vendors` (文档设计)
- 变更后: `customers` (实际实现)

**对业务与后续维护的影响**:
- 表名可能造成混淆（customers通常指客户）
- 建议后续统一为 `vendors` 或 `suppliers`

**是否建议回归文档设计**: ✅ 是，建议统一为 `vendors`

---

## 2. 字段命名

### 2.1 账单表字段 `bill_no` 而非 `invoice_no`

**变更对象**: 表 `invoices` 字段 `bill_no`

**变更原因**: 
- 前端代码中使用 `billNo` 字段
- 为适配前端，使用 `bill_no` 作为账单号字段

**变更前后对比**:
- 变更前: `invoice_no` (文档设计)
- 变更后: `bill_no` (实际实现)

**对业务与后续维护的影响**:
- 字段名与表名不一致（表名是invoices，字段是bill_no）
- 建议统一命名规范

**是否建议回归文档设计**: ⚠️ 可选，建议统一为 `invoice_no` 或表名改为 `bills`

---

### 2.2 供应商/客户表使用 `payment_terms` 而非 `payment_method`

**变更对象**: 表 `customers` 和 `ar_customers` 字段 `payment_terms`

**变更原因**: 
- 前端代码中使用 `paymentTerms` 字段
- 为适配前端，使用 `payment_terms`

**变更前后对比**:
- 变更前: `payment_method` (文档设计)
- 变更后: `payment_terms` (实际实现)

**对业务与后续维护的影响**:
- 字段名更符合业务语义（付款条款 vs 付款方式）
- 影响较小

**是否建议回归文档设计**: ❌ 否，`payment_terms` 更符合业务语义

---

### 2.3 分录明细表同时包含 `amount`、`debit`、`credit` 字段

**变更对象**: 表 `splits` 字段

**变更原因**: 
- 前端代码中需要 `debit` 和 `credit` 字段分别表示借方和贷方
- 同时保留 `amount` 字段用于计算（amount = debit - credit）

**变更前后对比**:
- 变更前: 仅 `amount` 字段（正数借方，负数贷方）
- 变更后: `amount`、`debit`、`credit` 三个字段

**对业务与后续维护的影响**:
- 增加字段冗余，但提高可读性
- 需要保证数据一致性（amount = debit - credit）

**是否建议回归文档设计**: ⚠️ 可选，建议保留 `debit` 和 `credit`，`amount` 可通过计算得出

---

## 3. 为适配前端新增的字段

### 3.1 实体类中的非数据库字段

**变更对象**: 多个实体类

**变更原因**: 
- 前端需要关联数据（如供应商名称、科目编码名称等）
- 通过DTO映射或实体类扩展字段提供

**具体字段**:

1. **Account.children** (List<Account>)
   - 用途: 构建科目树形结构
   - 来源: 【为适配前端新增】

2. **Split.accountCode** (String) 和 **Split.accountName** (String)
   - 用途: 分录明细中显示科目编码和名称
   - 来源: 【为适配前端新增】

3. **Customer.unpaidAmount** (BigDecimal) 和 **ArCustomer.unpaidAmount** (BigDecimal)
   - 用途: 列表展示应付/应收余额
   - 来源: 【为适配前端新增】
   - 说明: 通过计算得出，不存储在数据库

4. **Invoice.vendorName** (String)
   - 用途: 账单列表中显示供应商名称
   - 来源: 【为适配前端新增】
   - 说明: 通过JOIN查询得出

**对业务与后续维护的影响**:
- 不影响数据库结构
- 需要在Service层填充这些字段
- 建议使用DTO层进行字段映射

**是否建议回归文档设计**: ❌ 否，这些字段通过DTO或实体扩展提供，不影响数据库设计

---

## 4. 枚举值扩展

### 4.1 科目类型枚举

**变更对象**: `accounts.type` 字段

**变更原因**: 
- 前端需要五大类科目类型
- 文档设计已包含：asset/liability/equity/income/expense

**变更前后对比**:
- 变更前: 文档设计已包含
- 变更后: 保持一致

**对业务与后续维护的影响**: 无影响

**是否建议回归文档设计**: ✅ 已符合文档设计

---

### 4.2 交易状态枚举

**变更对象**: `transactions.status` 字段

**变更原因**: 
- 前端需要多种状态：draft/pending/posted

**变更前后对比**:
- 变更前: 文档设计
- 变更后: draft/pending/posted (与前端一致)

**对业务与后续维护的影响**: 无影响

**是否建议回归文档设计**: ✅ 已符合文档设计

---

## 5. 接口URL路径

### 5.1 API路径前缀 `/api`

**变更对象**: 所有接口路径

**变更原因**: 
- 前端代码中所有请求都使用 `/api` 前缀
- 后端通过Vite代理将 `/api` 转发到后端服务

**变更前后对比**:
- 变更前: 文档设计可能无前缀或使用其他前缀
- 变更后: 所有接口统一使用 `/api` 前缀

**对业务与后续维护的影响**:
- 通过代理配置实现，不影响后端实际路径
- 前端代码无需修改

**是否建议回归文档设计**: ❌ 否，通过代理配置实现，符合前后端分离架构

---

## 6. 分页参数

### 6.1 分页参数命名

**变更对象**: 分页接口参数

**变更原因**: 
- 前端使用 `page` 和 `pageSize` 作为分页参数
- 后端响应使用 `list`、`total`、`page`、`pageSize`

**变更前后对比**:
- 变更前: 可能使用 `current`、`size` 等
- 变更后: `page`、`pageSize` (与前端一致)

**对业务与后续维护的影响**: 无影响

**是否建议回归文档设计**: ❌ 否，与前端保持一致

---

## 7. 统一返回格式

### 7.1 ApiResult 结构

**变更对象**: 所有接口返回格式

**变更原因**: 
- 前端代码期望 `{code, message, data}` 格式
- code 为 200 或 0 表示成功

**变更前后对比**:
- 变更前: 可能使用其他格式
- 变更后: `{code: 200, message: "success", data: {}}`

**对业务与后续维护的影响**: 无影响，统一格式便于前端处理

**是否建议回归文档设计**: ❌ 否，统一返回格式符合RESTful规范

---

## 总结

### 需要回归文档设计的变更

1. ✅ **供应商表名**: `customers` → `vendors`
2. ⚠️ **账单号字段**: `bill_no` → `invoice_no` (或表名改为 `bills`)

### 建议保留的变更

1. ❌ **payment_terms**: 更符合业务语义
2. ❌ **分页参数命名**: 与前端保持一致
3. ❌ **统一返回格式**: 符合RESTful规范
4. ❌ **API路径前缀**: 通过代理实现，不影响后端

### 需要关注的变更

1. ⚠️ **splits表字段冗余**: `amount`、`debit`、`credit` 三个字段，需要保证一致性
2. ⚠️ **实体类扩展字段**: 建议使用DTO层进行字段映射，避免实体类污染

---

## 后续优化建议

1. **统一命名规范**: 制定前后端统一的命名规范文档
2. **DTO层完善**: 使用DTO进行字段映射，避免实体类扩展字段
3. **数据库表名优化**: 将 `customers` 表重命名为 `vendors` 或 `suppliers`
4. **字段一致性**: 统一账单相关表名和字段名

---

## 8. 依赖对齐（Spring Boot 3 兼容性）

### 8.1 MyBatis-Flex Starter 版本选择

**变更对象**: `pom.xml` 中的 MyBatis-Flex 依赖

**变更原因**: 
- Spring Boot 3.2.0 需要兼容的 MyBatis-Flex starter
- 原 `mybatis-flex-spring-boot-starter` 为 Spring Boot 2 版本
- 需要切换到 `mybatis-flex-spring-boot3-starter` 以兼容 Spring Boot 3

**变更前后对比**:
- 变更前: `mybatis-flex-spring-boot-starter` (Spring Boot 2 版本)
- 变更后: `mybatis-flex-spring-boot3-starter` (Spring Boot 3 版本)

**对业务与后续维护的影响**:
- 解决了启动时报错 "Invalid value type for attribute 'factoryBeanObjectType'" 的问题
- 确保与 Spring Boot 3 / Spring 6 完全兼容
- 避免了 MapperScanner 冲突

**是否建议回归文档设计**: ❌ 否，必须使用 Spring Boot 3 兼容版本

---

### 8.2 MyBatis-Spring 版本显式指定

**变更对象**: `pom.xml` 中显式引入 `mybatis-spring` 3.x 版本

**变更原因**: 
- MyBatis-Flex starter 可能传递依赖引入 `mybatis-spring` 2.x 版本
- Spring Boot 3 需要 `mybatis-spring` 3.x 系列（兼容 Spring 6）
- 显式排除并引入 3.x 版本确保依赖树正确

**变更前后对比**:
- 变更前: 依赖传递可能引入 `mybatis-spring` 2.x
- 变更后: 显式引入 `mybatis-spring` 3.0.3

**对业务与后续维护的影响**:
- 确保依赖树中所有 MyBatis 相关组件均为 Spring Boot 3 兼容版本
- 避免运行时类加载冲突

**是否建议回归文档设计**: ❌ 否，必须显式控制版本以确保兼容性



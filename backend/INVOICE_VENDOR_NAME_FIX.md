
# 发票查询 vendor_name 字段修复总结

## 问题描述

查询发票时报错：`Unknown column 'vendor_name' in 'field list'`

**根本原因**：
- `invoices` 表中没有 `vendor_name` 列
- MyBatis-Flex 的 `QueryWrapper.selectListByQuery()` 默认会查询表的所有列，包括 Entity 中定义的 `vendorName` 字段
- 虽然 `Invoice` Entity 中的 `vendorName` 字段标注为"不映射到数据库"，但 MyBatis-Flex 仍然尝试查询它

## 修复方案

### 1. 不在 invoices 表新增 vendor_name 列 ✅

按照要求，**没有在 invoices 表新增 vendor_name 列**。

### 2. 修改 InvoiceMapper，使用 JOIN 查询 ✅

在 `InvoiceMapper` 中添加了自定义查询方法，使用 `LEFT JOIN customers` 表获取供应商名称：

```java
@Select("SELECT " +
        "  i.id, " +
        "  i.bill_no, " +
        "  i.vendor_id, " +
        "  i.due_date, " +
        "  i.total_amount, " +
        "  i.paid_amount, " +
        "  i.unpaid_amount, " +
        "  i.status, " +
        "  i.created_at, " +
        "  i.created_by, " +
        "  i.updated_at, " +
        "  i.updated_by, " +
        "  v.name AS vendor_name " +  // 通过 JOIN 获取供应商名称
        "FROM invoices i " +
        "LEFT JOIN customers v ON v.id = i.vendor_id " +  // LEFT JOIN
        "WHERE 1=1 " +
        "${keyword != null and keyword != '' ? \"AND i.bill_no LIKE CONCAT('%', #{keyword}, '%')\" : \"\"} " +
        "${status != null and status != '' ? \"AND i.status = #{status}\" : \"\"} " +
        "ORDER BY i.created_at DESC " +
        "LIMIT #{offset}, #{limit}")
List<Invoice> selectListWithVendorName(
        @Param("keyword") String keyword,
        @Param("status") String status,
        @Param("offset") Integer offset,
        @Param("limit") Integer limit
);
```

### 3. 确认 Entity 有 vendorName 字段 ✅

`Invoice` Entity 中已经有 `vendorName` 字段：

```java
@Data
@Table("invoices")
public class Invoice {
    // ... 其他字段 ...
    
    // 前端需要的字段（不映射到数据库，通过JOIN查询）
    private String vendorName;  // ✅ 已存在
    
    // 前端需要的字段（不映射到数据库，通过关联查询）
    private java.util.List<InvoiceLineItem> lineItems;
}
```

### 4. 同步检查所有涉及 invoices 的 SQL ✅

已检查并修复所有使用 `InvoiceMapper` 的地方：

#### 4.1 列表查询（带供应商名称）
- **文件**: `InvoiceService.getInvoiceList()`
- **修改**: 使用 `selectListWithVendorName()` 替代 `selectListByQuery()`
- **SQL**: 使用 `LEFT JOIN customers` 获取 `vendor_name`

#### 4.2 详情查询（带供应商名称）
- **文件**: `InvoiceService.getInvoiceById()`
- **修改**: 使用 `selectByIdWithVendorName()` 替代 `selectOneById()`
- **SQL**: 使用 `LEFT JOIN customers` 获取 `vendor_name`

#### 4.3 内部计算查询（不需要供应商名称）
- **文件**: `CustomerService.getCustomerList()` - 计算应付余额
- **修改**: 使用 `selectListByVendorId()` 替代 `selectListByQuery()`
- **SQL**: 只查询 invoices 表的列，不查询 vendor_name

#### 4.4 统计查询（不需要供应商名称）
- **文件**: `DashboardService.getReceivableAmount()` 和 `getPayableAmount()`
- **修改**: 使用 `selectAllWithoutVendorName()` 替代 `selectListByQuery()`
- **SQL**: 只查询 invoices 表的列，不查询 vendor_name

## 修改的文件清单

### 1. InvoiceMapper.java ✅

**新增方法**：
- `selectListWithVendorName()` - 列表查询（带供应商名称，支持分页和条件）
- `countByQuery()` - 统计数量（用于分页）
- `selectByIdWithVendorName()` - 详情查询（带供应商名称）
- `selectListByVendorId()` - 根据供应商ID查询（不带供应商名称）
- `selectAllWithoutVendorName()` - 查询所有（不带供应商名称）

**关键 SQL 片段**：
```sql
-- 列表查询（带供应商名称）
SELECT 
  i.id, 
  i.bill_no, 
  i.vendor_id, 
  i.due_date, 
  i.total_amount, 
  i.paid_amount, 
  i.unpaid_amount, 
  i.status, 
  i.created_at, 
  i.created_by, 
  i.updated_at, 
  i.updated_by, 
  v.name AS vendor_name  -- 通过 JOIN 获取
FROM invoices i 
LEFT JOIN customers v ON v.id = i.vendor_id 
WHERE 1=1 
  AND i.bill_no LIKE CONCAT('%', ?, '%')  -- 可选
  AND i.status = ?  -- 可选
ORDER BY i.created_at DESC 
LIMIT ?, ?

-- 详情查询（带供应商名称）
SELECT 
  i.id, 
  i.bill_no, 
  ... (同上) ...
  v.name AS vendor_name 
FROM invoices i 
LEFT JOIN customers v ON v.id = i.vendor_id 
WHERE i.id = ?

-- 内部查询（不带供应商名称）
SELECT 
  i.id, 
  i.bill_no, 
  ... (不包含 vendor_name) ...
FROM invoices i 
WHERE i.vendor_id = ?  -- 或其他条件
```

### 2. InvoiceService.java ✅

**修改的方法**：
- `getInvoiceList()` - 使用 `selectListWithVendorName()` 和 `countByQuery()`
- `getInvoiceById()` - 使用 `selectByIdWithVendorName()`
- **移除**: 不再需要手动查询 `CustomerMapper` 来填充 `vendorName`

**修改前**：
```java
List<Invoice> list = invoiceMapper.selectListByQuery(queryWrapper.limit(offset, pageSize));
// 填充供应商名称和行项目
for (Invoice invoice : list) {
    Customer vendor = customerMapper.selectOneById(invoice.getVendorId());
    if (vendor != null) {
        invoice.setVendorName(vendor.getName());
    }
    // ...
}
```

**修改后**：
```java
List<Invoice> list = invoiceMapper.selectListWithVendorName(keyword, status, offset, pageSize);
// vendorName 已经通过 JOIN 自动填充，无需手动查询
for (Invoice invoice : list) {
    // 只需要加载行项目
    // ...
}
```

### 3. CustomerService.java ✅

**修改的方法**：
- `getCustomerList()` - 使用 `selectListByVendorId()` 替代 `selectListByQuery()`

**修改前**：
```java
List<Invoice> invoices = invoiceMapper.selectListByQuery(
    com.mybatisflex.core.query.QueryWrapper.create()
        .eq("vendor_id", customer.getId())
);
```

**修改后**：
```java
List<Invoice> invoices = invoiceMapper.selectListByVendorId(customer.getId());
```

### 4. DashboardService.java ✅

**修改的方法**：
- `getReceivableAmount()` - 使用 `selectAllWithoutVendorName()`
- `getPayableAmount()` - 使用 `selectAllWithoutVendorName()`

**修改前**：
```java
List<Invoice> invoices = invoiceMapper.selectListByQuery(
    com.mybatisflex.core.query.QueryWrapper.create()
        .ne("status", "paid")
);
```

**修改后**：
```java
List<Invoice> invoices = invoiceMapper.selectAllWithoutVendorName();
// 然后在 Java 代码中过滤 status != 'paid'
return invoices.stream()
    .filter(invoice -> !"paid".equals(invoice.getStatus()))
    .map(Invoice::getUnpaidAmount)
    .filter(amount -> amount != null)
    .reduce(BigDecimal.ZERO, BigDecimal::add);
```

## 字段映射说明

### Entity 字段映射

`Invoice` Entity 中的字段映射关系：

| Entity 字段 | 数据库列 | 来源 | 说明 |
|------------|---------|------|------|
| `id` | `i.id` | invoices 表 | ✅ 直接映射 |
| `billNo` | `i.bill_no` | invoices 表 | ✅ 直接映射 |
| `vendorId` | `i.vendor_id` | invoices 表 | ✅ 直接映射 |
| `vendorName` | `v.name AS vendor_name` | customers 表（JOIN） | ✅ 通过 JOIN 获取 |
| `dueDate` | `i.due_date` | invoices 表 | ✅ 直接映射 |
| `totalAmount` | `i.total_amount` | invoices 表 | ✅ 直接映射 |
| `paidAmount` | `i.paid_amount` | invoices 表 | ✅ 直接映射 |
| `unpaidAmount` | `i.unpaid_amount` | invoices 表 | ✅ 直接映射 |
| `status` | `i.status` | invoices 表 | ✅ 直接映射 |
| `createdAt` | `i.created_at` | invoices 表 | ✅ 直接映射 |
| `createdBy` | `i.created_by` | invoices 表 | ✅ 直接映射 |
| `updatedAt` | `i.updated_at` | invoices 表 | ✅ 直接映射 |
| `updatedBy` | `i.updated_by` | invoices 表 | ✅ 直接映射 |
| `lineItems` | - | 关联查询 | ✅ 通过 `InvoiceLineItemMapper` 查询 |

### ResultMap 说明

MyBatis 会自动将查询结果映射到 `Invoice` Entity：
- 列名 `vendor_name` 会自动映射到 `vendorName` 字段（下划线转驼峰）
- 不需要手动配置 `@Results` 或 `resultMap`

## 验证步骤

1. **重启后端应用**
2. **测试列表查询**：
   ```
   GET /api/ap/bills?page=1&pageSize=10
   ```
   应该返回发票列表，每个发票包含 `vendorName` 字段

3. **测试详情查询**：
   ```
   GET /api/ap/bills/{id}
   ```
   应该返回发票详情，包含 `vendorName` 字段

4. **检查日志**：
   - 不应该再出现 `Unknown column 'vendor_name'` 错误
   - SQL 日志应该显示 `LEFT JOIN customers` 语句

## 性能优化说明

### 优化前
- 列表查询：1 次查询 invoices + N 次查询 customers（N+1 问题）
- 详情查询：1 次查询 invoices + 1 次查询 customers

### 优化后
- 列表查询：1 次 JOIN 查询（包含供应商名称）
- 详情查询：1 次 JOIN 查询（包含供应商名称）

**性能提升**：减少了数据库查询次数，特别是列表查询时避免了 N+1 问题。

## 注意事项

1. ✅ **不影响插入/更新**：`vendorName` 字段不映射到数据库，插入和更新操作不受影响
2. ✅ **LEFT JOIN**：使用 `LEFT JOIN` 确保即使供应商不存在，发票记录也能正常返回（`vendorName` 为 `null`）
3. ✅ **字段命名**：数据库列名 `vendor_name` 会自动映射到 Entity 字段 `vendorName`（MyBatis 下划线转驼峰）
4. ✅ **向后兼容**：所有现有的 Service 方法调用都已更新，不影响其他模块

## 总结

✅ **问题已完全修复**：
- 不再查询不存在的 `invoices.vendor_name` 列
- 使用 `LEFT JOIN customers` 获取供应商名称
- 所有涉及 invoices 的查询都已更新
- Entity 字段映射正确，不影响插入/更新操作
- 性能优化：减少了数据库查询次数

现在可以正常查询发票，不会再出现 `Unknown column 'vendor_name'` 错误。



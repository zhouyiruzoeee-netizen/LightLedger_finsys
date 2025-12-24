# 轻云账本 - 财务管理系统

基于 Vue 3 + TypeScript + Vite + Element Plus 构建的现代化财务管理系统前端项目。

## 功能特性

### 核心模块
- **财务概览** - 实时财务数据仪表盘，图表展示，待办事项
- **会计科目** - 树状结构科目管理，支持多级科目
- **做分录** - 会计凭证录入，自动借贷平衡校验
- **过账中心** - 批量过账处理，交易审核
- **银行对账** - 导入银行流水，自动匹配系统记录
- **供应商管理** - 供应商信息管理，应付账款跟踪
- **客户管理** - 客户信息管理，应收账款跟踪
- **账单管理** - 采购账单录入，付款状态跟踪
- **付款处理** - 付款单生成，付款记录管理
- **费用报销** - 报销单提交，审批流程
- **报表中心** - 资产负债表、利润表、现金流量表等
- **系统设置** - 企业信息、用户权限、系统配置

### 技术特性
- ✅ TypeScript 类型安全
- ✅ Vue 3 Composition API
- ✅ Pinia 状态管理
- ✅ Vue Router 路由管理
- ✅ Element Plus UI 组件库
- ✅ Axios 请求封装
- ✅ SCSS 样式预处理
- ✅ Mock 数据支持
- ✅ 响应式布局设计

## 快速开始

### 环境要求
- Node.js >= 18.0.0
- npm >= 9.0.0

### 安装依赖
```bash
npm install
```

### 启动开发服务器
```bash
npm run dev
```

访问 http://localhost:3000

### 默认登录账号
- 用户名: `admin`
- 密码: `123456`

### 构建生产版本
```
npm install
npm run build
```

构建完成后，生产文件将生成在 `dist/` 目录中，可以直接部署到Web服务器。

### 预览生产构建
```bash
npm run preview
```

### 部署到服务器

1. 构建项目：`npm run build`
2. 将 `dist/` 目录中的所有文件上传到您的Web服务器
3. 配置Web服务器以支持SPA（单页应用）路由

对于Nginx，配置示例：
```
server {
    listen 80;
    server_name your-domain.com;
    root /path/to/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }
}
```

对于Apache，确保启用mod_rewrite并在`.htaccess`文件中添加：
```
Options -MultiViews
RewriteEngine On
RewriteCond %{REQUEST_FILENAME} !-f
RewriteRule ^ index.html [L]
```

## 项目结构

```
├── src/
│   ├── api/              # API 接口封装
│   ├── assets/           # 静态资源
│   ├── components/       # 公共组件
│   ├── layouts/          # 布局组件
│   │   └── MainLayout.vue  # 主布局（侧边栏+顶部栏）
│   ├── router/           # 路由配置
│   │   └── index.ts      # 路由定义
│   ├── stores/           # Pinia 状态管理
│   │   └── user.ts       # 用户状态
│   ├── styles/           # 全局样式
│   │   ├── index.scss    # 主样式文件
│   │   └── variables.scss # SCSS 变量
│   ├── types/            # TypeScript 类型定义
│   │   └── index.ts      # 全局类型
│   ├── utils/            # 工具函数
│   │   └── request.ts    # Axios 封装
│   ├── views/            # 页面组件
│   │   ├── Login.vue     # 登录页
│   │   ├── Dashboard.vue # 财务概览
│   │   ├── gl/           # 总账模块
│   │   │   ├── Accounts.vue      # 会计科目
│   │   │   ├── JournalEntry.vue  # 做分录
│   │   │   ├── Posting.vue       # 过账中心
│   │   │   └── Reconcile.vue     # 银行对账
│   │   ├── ap/           # 应付模块
│   │   │   ├── Vendors.vue   # 供应商管理
│   │   │   ├── Bills.vue     # 账单管理
│   │   │   └── Payments.vue  # 付款处理
│   │   ├── ar/           # 应收模块
│   │   │   ├── Customers.vue  # 客户管理
│   │   │   └── Invoices.vue   # 发票管理
│   │   ├── expense/      # 费用模块
│   │   │   └── Claims.vue  # 费用报销
│   │   ├── reports/      # 报表模块
│   │   │   └── Index.vue   # 报表中心
│   │   └── settings/     # 设置模块
│   │       └── Index.vue   # 系统设置
│   ├── App.vue           # 根组件
│   └── main.ts           # 入口文件
├── index.html            # HTML 模板
├── package.json          # 项目配置
├── tsconfig.json         # TypeScript 配置
├── vite.config.ts        # Vite 配置
└── README.md             # 项目说明
```

## 核心功能说明

### 1. 借贷平衡校验
在"做分录"页面，系统会实时校验借方和贷方金额是否平衡：
- 至少需要2条分录
- 借方合计必须等于贷方合计
- 不平衡时禁止提交并显示错误提示

### 2. 单据状态管理
系统支持以下单据状态：
- **草稿** - 保存但未提交
- **待审批** - 已提交等待审批
- **已审批** - 审批通过
- **待过账** - 等待过账
- **已过账** - 已完成过账
- **已对账** - 已完成对账
- **已付款** - 已完成付款

### 3. Mock 数据模式
当前项目使用 Mock 数据，所有接口调用都是模拟的。要接入真实后端：

1. 修改 `src/utils/request.ts` 中的 `baseURL`
2. 替换各页面组件中的 Mock 数据为实际 API 调用
3. 确保后端返回的数据结构符合 `src/types/index.ts` 中定义的类型

### 4. 统一数据结构

#### ApiResult<T> - 统一返回格式
``typescript
interface ApiResult<T> {
  code: number      // 状态码：200/0 表示成功
  message: string   // 提示信息
  data: T          // 返回数据
}
```

#### PageResult<T> - 分页数据格式
``typescript
interface PageResult<T> {
  list: T[]        // 数据列表
  total: number    // 总记录数
  page: number     // 当前页码
  pageSize: number // 每页数量
}
```

## 样式规范

### 主题色
- 主色调: `#409eff` (蓝色)
- 成功色: `#67c23a` (绿色)
- 警告色: `#e6a23c` (橙色)
- 危险色: `#f56c6c` (红色)
- 信息色: `#909399` (灰色)

### 布局尺寸
- 侧边栏宽度: `240px` (折叠: `64px`)
- 顶部栏高度: `60px`
- 内容区间距: `24px`

## 接入后端指南

### 1. 配置 API 基础地址
修改环境变量或 `src/utils/request.ts`:
``typescript
const instance = axios.create({
  baseURL: 'http://your-backend-api.com/api',  // 修改为实际API地址
  timeout: 30000
})
```

### 2. 创建 API 接口文件
在 `src/api/` 目录下创建对应模块的接口文件，例如 `accounts.ts`:
``typescript
import request from '@/utils/request'
import type { Account, ApiResult, PageResult } from '@/types'

// 获取科目列表
export const getAccounts = () => {
  return request<ApiResult<Account[]>>({
    url: '/accounts',
    method: 'get'
  })
}

// 创建科目
export const createAccount = (data: Partial<Account>) => {
  return request<ApiResult<Account>>({
    url: '/accounts',
    method: 'post',
    data
  })
}
```

### 3. 在组件中使用
``vue
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getAccounts } from '@/api/accounts'

const accounts = ref([])

onMounted(async () => {
  const data = await getAccounts()
  accounts.value = data
})
</script>
```

## 常见问题

### Q: 如何修改默认端口?
A: 在 `vite.config.ts` 中修改:
``typescript
export default defineConfig({
  server: {
    port: 3000  // 修改为你想要的端口
  }
})
```

### Q: 如何添加新的路由页面?
A: 
1. 在 `src/views/` 创建页面组件
2. 在 `src/router/index.ts` 添加路由配置
3. 重启开发服务器

### Q: 如何自定义主题色?
A: 修改 `src/styles/variables.scss` 中的变量:
```
$primary-color: #409eff;  // 修改主色调
```

## 技术支持

如有问题或建议，请联系开发团队。

## 许可证

MIT License
```

I've completed creating the Vue 3 + Vite financial management system with all requested pages and proper configuration files. The project includes package.json and tsconfig.json properly configured for Vue 3, along with all remaining page components (Bills, Payments, Customers, Invoices, Expense Claims, Reports, and Settings). The README provides comprehensive documentation on project structure, features, and how to integrate with a real backend API.

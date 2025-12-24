import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router"
import { useUserStore } from "@/stores/user"
import { getCurrentUser } from "@/api/auth"

const routes: RouteRecordRaw[] = [
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/Login.vue"),
    meta: { title: "登录" },
  },
  {
    path: "/",
    component: () => import("@/layouts/MainLayout.vue"),
    redirect: "/dashboard",
    children: [
      {
        path: "dashboard",
        name: "Dashboard",
        component: () => import("@/views/Dashboard.vue"),
        meta: { title: "财务概览", icon: "Odometer" },
      },
      {
        path: "gl",
        meta: { title: "总账", icon: "Document" },
        children: [
          {
            path: "accounts",
            name: "Accounts",
            component: () => import("@/views/gl/Accounts.vue"),
            meta: { title: "会计科目", icon: "List" },
          },
          {
            path: "accounts/new",
            name: "AccountNew",
            component: () => import("@/views/gl/accounts/New.vue"),
            meta: { title: "新增科目", hidden: true },
          },
          {
            path: "accounts/:id/edit",
            name: "AccountEdit",
            component: () => import("@/views/gl/accounts/Edit.vue"),
            meta: { title: "编辑科目", hidden: true },
          },
          {
            path: "posting",
            name: "Posting",
            component: () => import("@/views/gl/Posting.vue"),
            meta: { title: "过账中心", icon: "Checked" },
          },
          {
            path: "income-expense",
            name: "IncomeExpense",
            component: () => import("@/views/gl/IncomeExpense.vue"),
            meta: { title: "收支管理", icon: "Money" },
          },
          {
            path: "journal-entry",
            name: "JournalEntry",
            component: () => import("@/views/gl/JournalEntry.vue"),
            meta: { title: "做分录", icon: "DocumentAdd", hidden: true },
          },
          {
            path: "reconcile",
            name: "Reconcile",
            component: () => import("@/views/gl/Reconcile.vue"),
            meta: { title: "对账", icon: "Connection" },
          },
        ],
      },
      {
        path: "ap",
        meta: { title: "应付（采购）", icon: "ShoppingCart" },
        children: [
          {
            path: "vendors",
            name: "Vendors",
            component: () => import("@/views/ap/Vendors.vue"),
            meta: { title: "供应商", icon: "OfficeBuilding" },
          },
          {
            path: "vendors/new",
            name: "VendorNew",
            component: () => import("@/views/ap/vendors/New.vue"),
            meta: { title: "新增供应商", hidden: true },
          },
          {
            path: "vendors/:id",
            name: "VendorDetail",
            component: () => import("@/views/ap/vendors/Detail.vue"),
            meta: { title: "供应商详情", hidden: true },
          },
          {
            path: "vendors/:id/edit",
            name: "VendorEdit",
            component: () => import("@/views/ap/vendors/Edit.vue"),
            meta: { title: "编辑供应商", hidden: true },
          },
          {
            path: "bills",
            name: "Bills",
            component: () => import("@/views/ap/Bills.vue"),
            meta: { title: "账单管理", icon: "Tickets" },
          },
          {
            path: "bills/new",
            name: "BillNew",
            component: () => import("@/views/ap/bills/New.vue"),
            meta: { title: "新建账单", icon: "DocumentAdd", hidden: true },
          },
          {
            path: "bills/:id",
            name: "BillDetail",
            component: () => import("@/views/ap/bills/Detail.vue"),
            meta: { title: "账单详情", icon: "Document", hidden: true },
          },
          {
            path: "bills/:id/edit",
            name: "BillEdit",
            component: () => import("@/views/ap/bills/Edit.vue"),
            meta: { title: "编辑账单", icon: "Edit", hidden: true },
          },
          {
            path: "payments",
            name: "Payments",
            component: () => import("@/views/ap/Payments.vue"),
            meta: { title: "付款处理", icon: "Wallet" },
          },
        ],
      },
      {
        path: "ar",
        meta: { title: "应收（销售）", icon: "Money" },
        children: [
          {
            path: "customers",
            name: "Customers",
            component: () => import("@/views/ar/Customers.vue"),
            meta: { title: "客户", icon: "User" },
          },
          {
            path: "customers/new",
            name: "CustomerNew",
            component: () => import("@/views/ar/customers/New.vue"),
            meta: { title: "新增客户", hidden: true },
          },
          {
            path: "customers/:id",
            name: "CustomerDetail",
            component: () => import("@/views/ar/customers/Detail.vue"),
            meta: { title: "客户详情", hidden: true },
          },
          {
            path: "customers/:id/edit",
            name: "CustomerEdit",
            component: () => import("@/views/ar/customers/Edit.vue"),
            meta: { title: "编辑客户", hidden: true },
          },
          {
            path: "invoices",
            name: "Invoices",
            component: () => import("@/views/ar/Invoices.vue"),
            meta: { title: "发票管理", icon: "Document" },
          },
          {
            path: "invoices/new",
            name: "InvoiceNew",
            component: () => import("@/views/ar/invoices/new.vue"),
            meta: { title: "新建发票", icon: "DocumentAdd", hidden: true },
          },
          {
            path: "invoices/:id",
            name: "InvoiceDetail",
            component: () => import("@/views/ar/invoices/[id].vue"),
            meta: { title: "发票详情", icon: "Document", hidden: true },
          },
          {
            path: "invoices/:id/edit",
            name: "InvoiceEdit",
            component: () => import("@/views/ar/invoices/[id]/edit.vue"),
            meta: { title: "编辑发票", icon: "Edit", hidden: true },
          },
        ],
      },
      {
        path: "expense",
        meta: { title: "费用", icon: "CreditCard" },
        children: [
          {
            path: "claims",
            name: "ExpenseClaims",
            component: () => import("@/views/expense/Claims.vue"),
            meta: { title: "费用报销", icon: "Wallet" },
          },
          {
            path: "claims/new",
            name: "ExpenseClaimNew",
            component: () => import("@/views/expense/claims/New.vue"),
            meta: { title: "新建报销单", hidden: true },
          },
          {
            path: "claims/:id",
            name: "ExpenseClaimDetail",
            component: () => import("@/views/expense/claims/Detail.vue"),
            meta: { title: "报销单详情", hidden: true },
          },
          {
            path: "claims/:id/edit",
            name: "ExpenseClaimEdit",
            component: () => import("@/views/expense/claims/Edit.vue"),
            meta: { title: "编辑报销单", hidden: true },
          },
        ],
      },
      {
        path: "reports",
        name: "Reports",
        component: () => import("@/views/reports/Index.vue"),
        meta: { title: "报表中心", icon: "DataAnalysis" },
      },
      {
        path: "reports/balance-sheet",
        name: "BalanceSheet",
        component: () => import("@/views/reports/BalanceSheet.vue"),
        meta: { title: "资产负债表", hidden: true },
      },
      {
        path: "reports/income-statement",
        name: "IncomeStatement",
        component: () => import("@/views/reports/IncomeStatement.vue"),
        meta: { title: "利润表", hidden: true },
      },
      {
        path: "reports/cash-flow-statement",
        name: "CashFlowStatement",
        component: () => import("@/views/reports/CashFlowStatement.vue"),
        meta: { title: "现金流量表", hidden: true },
      },
      {
        path: "settings",
        name: "Settings",
        component: () => import("@/views/settings/Index.vue"),
        meta: { title: "系统设置", icon: "Setting" },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()

  if (to.path === "/login") {
    next()
  } else {
    if (!userStore.token) {
      next("/login")
    } else {
      // 如果用户信息不存在，尝试获取
      if (!userStore.userInfo) {
        try {
          const userInfo = await getCurrentUser()
          userStore.setUserInfo(userInfo)
        } catch (error) {
          // 如果获取用户信息失败，可能是token过期，跳转到登录页
          userStore.logout()
          next("/login")
          return
        }
      }
      next()
    }
  }
})

export default router
export interface ApiResult<T = any> {
  code: number
  message: string
  data: T
}

export interface PageResult<T = any> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export interface Account {
  id: string | number
  code: string
  name: string
  type: string
  parentId?: string | number | null
  balance: number
  level: number
  currency: string
  status?: string
  children?: Account[]
}

export interface JournalEntry {
  id: string
  date: string
  reference: string
  currency: string
  description: string
  items: JournalEntryItem[]
  status: "draft" | "posted"
  attachments?: string[]
}

export interface JournalEntryItem {
  accountId: string
  accountCode?: string
  accountName?: string
  description: string
  debit: number
  credit: number
  taxRate: number
  department?: string
}

export interface BankTransaction {
  id: string
  date: string
  description: string
  amount: number
  balance: number
  reference?: string
  matched?: boolean
}

export interface SystemRecord {
  id: string
  date: string
  reference: string
  description: string
  amount: number
  matched?: boolean
}

export interface Bill {
  id: string
  billNo: string
  vendorId: string
  vendorName: string
  dueDate: string
  totalAmount: number
  paidAmount: number
  unpaidAmount: number
  status: "draft" | "pending" | "partial" | "paid" | "overdue"
}

export interface Vendor {
  id: string
  code: string
  name: string
  contactPerson: string
  contactPhone: string
  contactEmail: string
  paymentTerms: string
  unpaidAmount: number
  status: "active" | "inactive"
}

export interface Customer {
  id: string
  code: string
  name: string
  contactPerson: string
  contactPhone: string
  contactEmail: string
  paymentTerms: string
  unpaidAmount: number
  status: "active" | "inactive"
}

export interface Invoice {
  id: string
  billNo?: string
  invoiceNo?: string
  vendorId?: string
  customerId?: string
  vendorName?: string
  customerName?: string
  date?: string
  dueDate?: string
  totalAmount?: number
  amount?: number
  paidAmount?: number
  received?: number
  unpaidAmount?: number
  unpaid?: number
  status: 'draft' | 'pending' | 'partial' | 'paid' | 'overdue'
  createdAt?: string
  lineItems?: InvoiceLineItem[]
}

export interface InvoiceLineItem {
  id?: string
  description: string
  quantity: number
  unitPrice: number
  amount: number
  accountCode?: string // 收入科目编码
}

export interface Transaction {
  id: string
  date: string
  reference: string
  description: string
  amount: number
  type: "rent" | "purchase" | "sale" | "expense"
  status: "pending" | "approved" | "posted"
}

export interface ExpenseClaim {
  id: string
  claimNo: string
  title: string
  employee: string
  department: string
  date: string
  amount: number
  status: "draft" | "pending" | "approved" | "rejected"
  approver?: string
  approvalDate?: string
}

export interface Report {
  id: string
  name: string
  type: string
  creator: string
  createTime: string
  format: "PDF" | "Excel"
}

export interface User {
  id?: string | number
  username?: string
  name: string
  email?: string
  role: string
  status?: "active" | "inactive"
  lastLogin?: string | Date
  password?: string
  newPassword?: string
}

export interface Company {
  name: string
  taxId: string
  scale: string
  registeredCapital: number
  legalPerson: string
  contactPhone: string
  address: string
}

export interface DashboardStats {
  revenue: number
  revenueChange: number
  cost: number
  costChange: number
  profit: number
  profitChange: number
  pendingItems: number
  receivable: number
  payable: number
  cashFlow: number
  cashFlowChange: number
}
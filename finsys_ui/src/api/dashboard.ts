import request from '@/utils/request'

export interface DashboardStats {
  revenue: number
  revenueChange: number
  cost: number
  costChange: number
  profit: number
  profitChange: number
  cashFlow: number
  cashFlowChange: number
  receivable: number
  payable: number
  pendingItems: number
}

export interface RecentTransaction {
  id: number
  date: string
  reference: string
  description: string
  type: string
  amount: number
  status: string
}

export interface MonthlyIncomeExpense {
  month: string
  monthLabel: string
  income: number
  expense: number
  total: number
}

export function getDashboardSummary() {
  return request.get<DashboardStats>('/dashboard/summary')
}

export function getRecentTransactions(limit: number = 5) {
  return request.get<RecentTransaction[]>('/gl/postings/posted', {
    params: { page: 1, pageSize: limit }
  })
}

export function getMonthlyIncomeExpense() {
  return request.get<MonthlyIncomeExpense[]>('/dashboard/monthly-income-expense')
}




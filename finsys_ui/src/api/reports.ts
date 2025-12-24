import request from '@/utils/request'

export interface BalanceSheetData {
  reportDate: string
  assets: BalanceSheetItem[]
  totalAssets: number
  liabilities: BalanceSheetItem[]
  totalLiabilities: number
  equity: BalanceSheetItem[]
  totalEquity: number
  balanced: boolean
}

export interface BalanceSheetItem {
  name: string
  amount: number
  items?: BalanceSheetItem[]
}

export interface IncomeStatementData {
  startDate: string
  endDate: string
  operatingIncome: number
  operatingCost: number
  sellingExpenses: number
  adminExpenses: number
  financialExpenses: number
  operatingProfit: number
  nonOperatingIncome: number
  nonOperatingExpenses: number
  totalProfit: number
  incomeTax: number
  netProfit: number
}

export interface CashFlowStatementData {
  startDate: string
  endDate: string
  operating: CashFlowItem[]
  netOperatingCashFlow: number
  investing: CashFlowItem[]
  netInvestingCashFlow: number
  financing: CashFlowItem[]
  netFinancingCashFlow: number
  netCashIncrease: number
  beginningCash: number
  endingCash: number
}

export interface CashFlowItem {
  name: string
  amount: number
}

export function getBalanceSheet(reportDate?: string) {
  return request.get<BalanceSheetData>('/reports/balance-sheet', {
    params: reportDate ? { reportDate } : {}
  })
}

export function getIncomeStatement(startDate?: string, endDate?: string) {
  return request.get<IncomeStatementData>('/reports/income-statement', {
    params: {
      startDate,
      endDate
    }
  })
}

export function getCashFlowStatement(startDate?: string, endDate?: string) {
  return request.get<CashFlowStatementData>('/reports/cash-flow-statement', {
    params: {
      startDate,
      endDate
    }
  })
}


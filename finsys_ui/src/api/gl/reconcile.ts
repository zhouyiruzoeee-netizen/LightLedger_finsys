import request from '@/utils/request'

export interface SplitDetail {
  id: string
  accountId: number
  accountCode: string
  accountName: string
  description?: string
  debit: number
  credit: number
  isSelectedAccount?: boolean
}

export interface TransactionDetail {
  id: string
  splitId: string
  date: string | Date
  reference: string
  description: string
  debit: number
  credit: number
  selected?: boolean
  splits?: SplitDetail[]
  isBalanced?: boolean
  totalDebit?: number
  totalCredit?: number
}

export interface ReconcileData {
  accountId: number
  reconcileDate: string | Date
  beginningBalance: number
  endingBalance?: number
  calculatedBalance?: number
  difference?: number
  transactionDetails: TransactionDetail[]
}

export interface ConfirmReconciliationRequest {
  accountId: number | string
  reconcileDate: string
  endingBalance: number
  selectedSplitIds: number[]
}

export function getReconcileData(accountId: number | string, reconcileDate: string) {
  return request.get<ReconcileData>('/gl/reconcile', {
    params: {
      accountId,
      reconcileDate
    }
  })
}

export function confirmReconciliation(data: ConfirmReconciliationRequest) {
  return request.post<any>('/gl/reconcile/confirm', data)
}


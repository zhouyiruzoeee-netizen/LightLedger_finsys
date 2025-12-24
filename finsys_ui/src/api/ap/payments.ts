import request from '@/utils/request'
import type { Payment, Bill } from '@/types'
import type { PageResult } from '@/types'

export interface PaymentCreateRequest {
  invoiceId: number
  paymentDate?: string
  paymentMethod?: string
  accountId?: number
  amount: number
}

/**
 * 获取待付款账单列表
 */
export function getPendingBills(vendorId?: number | string, status?: string) {
  return request.get<Bill[]>('/ap/payments/pending', {
    params: { vendorId, status }
  })
}

/**
 * 创建付款记录
 */
export function createPayment(data: PaymentCreateRequest) {
  return request.post<Payment>('/ap/payments', data)
}

/**
 * 获取付款记录列表
 */
export function getPaymentList(page: number = 1, pageSize: number = 10) {
  return request.get<PageResult<Payment>>('/ap/payments', {
    params: { page, pageSize }
  })
}


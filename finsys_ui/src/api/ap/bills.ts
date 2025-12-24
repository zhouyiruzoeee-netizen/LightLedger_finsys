import request from '@/utils/request'
import type { Bill } from '@/types'
import type { PageResult } from '@/types'

export interface BillListParams {
  keyword?: string
  status?: string
  page?: number
  pageSize?: number
}

export function getBillList(params: BillListParams = {}) {
  return request.get<PageResult<Bill>>('/ap/bills', { params })
}

export function getBillById(id: string | number) {
  return request.get<Bill>(`/ap/bills/${id}`)
}

export function createBill(data: any) {
  return request.post<Bill>('/ap/bills', data)
}

export function updateBill(id: string | number, data: any) {
  return request.put<Bill>(`/ap/bills/${id}`, data)
}

export function deleteBill(id: string | number) {
  return request.delete(`/ap/bills/${id}`)
}


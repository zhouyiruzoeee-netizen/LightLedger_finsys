import request from '@/utils/request'
import type { ExpenseClaim, PageResult } from '@/types'

export interface ClaimListParams {
  status?: string
  page?: number
  pageSize?: number
}

export function getClaimList(params: ClaimListParams = {}) {
  return request.get<PageResult<ExpenseClaim>>('/expense/claims', { params })
}

export function getClaimById(id: string | number) {
  return request.get<ExpenseClaim>(`/expense/claims/${id}`)
}

export function createClaim(data: Partial<ExpenseClaim>) {
  return request.post<ExpenseClaim>('/expense/claims', data)
}

export function updateClaim(id: string | number, data: Partial<ExpenseClaim>) {
  return request.put<ExpenseClaim>(`/expense/claims/${id}`, data)
}

export function deleteClaim(id: string | number) {
  return request.delete(`/expense/claims/${id}`)
}


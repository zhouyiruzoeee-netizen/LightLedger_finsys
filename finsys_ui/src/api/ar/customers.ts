import request from '@/utils/request'
import type { Customer } from '@/types'
import type { PageResult } from '@/types'

export interface CustomerListParams {
  keyword?: string
  status?: string
  page?: number
  pageSize?: number
}

export interface CustomerFormData {
  name: string
  code?: string
  contactPerson?: string
  contactPhone?: string
  contactEmail?: string
  paymentTerms?: string
  status?: string
}

export function getCustomerList(params: CustomerListParams = {}) {
  return request.get<PageResult<Customer>>('/ar/customers', { params })
}

export function getCustomerById(id: number | string) {
  return request.get<Customer>(`/ar/customers/${id}`)
}

export function createCustomer(data: CustomerFormData) {
  return request.post<Customer>('/ar/customers', data)
}

export function updateCustomer(id: number | string, data: CustomerFormData) {
  return request.put<Customer>(`/ar/customers/${id}`, data)
}

export function deleteCustomer(id: number | string) {
  return request.delete(`/ar/customers/${id}`)
}


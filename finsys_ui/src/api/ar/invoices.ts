import request from '@/utils/request'
import type { PageResult, Invoice } from '@/types'

export interface InvoiceListParams {
  keyword?: string
  status?: string
  page?: number
  pageSize?: number
}

export function getInvoiceList(params: InvoiceListParams = {}) {
  return request.get<PageResult<Invoice>>('/ar/invoices', { params })
}

export function getInvoiceById(id: string | number) {
  return request.get<Invoice>(`/ar/invoices/${id}`)
}

export function createInvoice(data: Partial<Invoice>) {
  return request.post<Invoice>('/ar/invoices', data)
}

export function updateInvoice(id: string | number, data: Partial<Invoice>) {
  return request.put<Invoice>(`/ar/invoices/${id}`, data)
}

export function deleteInvoice(id: string | number) {
  return request.delete(`/ar/invoices/${id}`)
}


import request from '@/utils/request'
import type { Vendor } from '@/types'
import type { PageResult } from '@/types'

export interface VendorListParams {
  keyword?: string
  status?: string
  page?: number
  pageSize?: number
}

export interface VendorFormData {
  name: string
  code: string
  contactPerson?: string
  contactPhone?: string
  contactEmail?: string
  paymentTerms?: string
  status?: string
}

/**
 * 获取供应商列表
 */
export function getVendorList(params: VendorListParams = {}) {
  return request.get<PageResult<Vendor>>('/ap/vendors', { params })
}

/**
 * 根据ID获取供应商详情
 */
export function getVendorById(id: number | string) {
  return request.get<Vendor>(`/ap/vendors/${id}`)
}

/**
 * 创建供应商
 */
export function createVendor(data: VendorFormData) {
  return request.post<Vendor>('/ap/vendors', data)
}

/**
 * 更新供应商
 */
export function updateVendor(id: number | string, data: VendorFormData) {
  return request.put<Vendor>(`/ap/vendors/${id}`, data)
}

/**
 * 删除供应商
 */
export function deleteVendor(id: number | string) {
  return request.delete(`/ap/vendors/${id}`)
}


import request from '@/utils/request'
import type { Company, User } from '@/types'

export function getCompanyInfo() {
  return request.get<Company>('/settings/company')
}

export function updateCompanyInfo(data: Company) {
  return request.put<Company>('/settings/company', data)
}

export function getUserList() {
  return request.get<User[]>('/settings/users')
}

export function createUser(data: Partial<User>) {
  return request.post<User>('/settings/users', data)
}

export function updateUser(id: string | number, data: Partial<User>) {
  return request.put<User>(`/settings/users/${id}`, data)
}

export function deleteUser(id: string | number) {
  return request.delete(`/settings/users/${id}`)
}


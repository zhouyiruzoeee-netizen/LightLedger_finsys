import request from '@/utils/request'
import type { Account } from '@/types'

export function getAccountTree() {
  return request.get<Account[]>('/gl/accounts/tree')
}

export function getFlatAccounts() {
  return request.get<Account[]>('/gl/accounts/flat')
}

export function createAccount(data: Partial<Account>) {
  return request.post<Account>('/gl/accounts', data)
}

export function updateAccount(id: number | string, data: Partial<Account>) {
  return request.put<Account>(`/gl/accounts/${id}`, data)
}

export function deleteAccount(id: number | string) {
  return request.delete(`/gl/accounts/${id}`)
}

export function getAccountTransactions(id: number | string) {
  return request.get<any[]>(`/gl/accounts/${id}/transactions`)
}


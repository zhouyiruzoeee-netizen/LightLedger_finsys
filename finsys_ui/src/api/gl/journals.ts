import request from '@/utils/request'
import type { Transaction, JournalEntry } from '@/types'

export interface JournalEntryRequest {
  date: string
  reference: string
  description?: string
  currency: string
  status?: string
  items: JournalEntryItem[]
}

export interface JournalEntryItem {
  accountId: number
  description?: string
  debit: number
  credit: number
  taxRate?: number
  department?: string
}

export function createJournal(data: JournalEntryRequest) {
  return request.post<Transaction>('/gl/journals', data)
}

export function getJournalList(params: { status?: string; page?: number; pageSize?: number } = {}) {
  return request.get<Transaction[]>('/gl/journals', { params })
}

export function getJournalById(id: string | number) {
  return request.get<Transaction>(`/gl/journals/${id}`)
}

export function updateJournal(id: string | number, data: JournalEntryRequest) {
  return request.put<Transaction>(`/gl/journals/${id}`, data)
}

export function submitJournal(id: string | number) {
  return request.post<Transaction>(`/gl/journals/${id}/submit`)
}


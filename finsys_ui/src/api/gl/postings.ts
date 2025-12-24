import request from '@/utils/request'

export interface PostingTransaction {
  id: number
  date: string
  reference: string
  description: string
  amount: number
  type: string
  status: string
  balance?: number
  postedAt?: string
}

export interface BatchPostRequest {
  ids: number[]
}

export function getPendingTransactions() {
  return request.get<PostingTransaction[]>('/gl/postings/pending')
}

export function getPostedTransactions(page: number = 1, pageSize: number = 10) {
  return request.get<PostingTransaction[]>('/gl/postings/posted', {
    params: { page, pageSize }
  })
}

export function batchPost(ids: number[]) {
  return request.post<void>('/gl/postings/batch-post', { ids })
}


import request from '@/utils/request'

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  userInfo: {
    id: string
    name: string
    email: string
    role: string
  }
}

export interface UserInfo {
  id: string
  name: string
  email: string
  role: string
}

export function login(data: LoginRequest) {
  return request.post<LoginResponse>('/auth/login', data)
}

export function getCurrentUser() {
  return request.get<UserInfo>('/auth/me')
}




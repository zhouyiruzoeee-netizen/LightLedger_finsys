import axios, { type AxiosInstance, type AxiosResponse } from "axios"
import { ElMessage } from "element-plus"
import { useUserStore } from "@/stores/user"
import router from "@/router"

const instance: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
  timeout: 30000,
  headers: {
    "Content-Type": "application/json",
  },
})

// 不需要携带 token 的接口白名单
const NO_AUTH_REQUIRED = [
  '/auth/login',
  '/auth/register',
  '/auth/captcha',
  '/auth/refresh',
]

// Request interceptor
instance.interceptors.request.use(
  (config) => {
    // 检查当前请求是否在白名单中
    const url = config.url || ''
    const isPublicApi = NO_AUTH_REQUIRED.some(path => url.includes(path))
    
    // 只有非公开接口才添加 token
    if (!isPublicApi) {
      // 优先从 cookie 读取 Admin-Token，如果没有则从 localStorage 读取 token
      const getCookie = (name: string) => {
        const value = `; ${document.cookie}`
        const parts = value.split(`; ${name}=`)
        if (parts.length === 2) return parts.pop()?.split(';').shift()
        return null
      }
      
      let token = getCookie('Admin-Token')
      if (!token) {
        const userStore = useUserStore()
        token = userStore.token
      }
      
      // 如果 token 是 mock-token，则跳过（避免使用 mock token）
      if (token && !token.startsWith('mock-token')) {
        config.headers.Authorization = `Bearer ${token}`
      }
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  },
)

// Response interceptor
instance.interceptors.response.use(
  (response: AxiosResponse) => {
    const { code, message, data } = response.data
    if (code === 200 || code === 0) {
      return data
    } else {
      ElMessage.error(message || "请求失败")
      return Promise.reject(new Error(message || "请求失败"))
    }
  },
  (error) => {
    const userStore = useUserStore() // Moved hook call to the top level
    if (error.response) {
      const { status } = error.response
      if (status === 401) {
        ElMessage.error("登录已过期，请重新登录")
        userStore.logout()
        router.push("/login")
      } else if (status === 403) {
        ElMessage.error("没有权限访问")
      } else if (status === 404) {
        ElMessage.error("请求的资源不存在")
      } else if (status >= 500) {
        ElMessage.error("服务器错误")
      }
    } else {
      ElMessage.error("网络错误，请检查网络连接")
    }
    return Promise.reject(error)
  },
)

export default instance

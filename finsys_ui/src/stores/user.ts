import { defineStore } from "pinia"
import { ref } from "vue"

export const useUserStore = defineStore("user", () => {
  const token = ref<string>(localStorage.getItem("token") || "")
  const userInfo = ref<any>(null)
  const currentCompany = ref<string>("示例企业有限公司")
  const currentPeriod = ref<string>("2025年12月")

  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem("token", newToken)
  }

  const setUserInfo = (info: any) => {
    userInfo.value = info
  }

  const logout = () => {
    token.value = ""
    userInfo.value = null
    localStorage.removeItem("token")
  }

  const setCompany = (company: string) => {
    currentCompany.value = company
  }

  const setPeriod = (period: string) => {
    currentPeriod.value = period
  }

  return {
    token,
    userInfo,
    currentCompany,
    currentPeriod,
    setToken,
    setUserInfo,
    logout,
    setCompany,
    setPeriod,
  }
})

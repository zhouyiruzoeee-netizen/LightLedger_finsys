declare module 'element-plus' {
  export const ElMessage: {
    success(message: string): void
    error(message: string): void
    warning(message: string): void
    info(message: string): void
  }
  
  // 允许导出所有 Element Plus 的类型
  const content: any
  export default content
  export = content
}


<template>
  <div class="account-new-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>新增科目</h3>
            <p class="subtitle">填写科目基本信息</p>
          </div>
          <div class="actions">
            <el-button @click="handleCancel">取消</el-button>
            <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
          </div>
        </div>
      </template>

      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="120px"
        style="max-width: 600px; margin: 0 auto;"
      >
        <el-form-item label="上级科目">
          <el-tree-select
            v-model="form.parentId"
            :data="accountTree"
            :props="{ children: 'children', label: 'name', value: 'id' }"
            check-strictly
            placeholder="请选择上级科目（可选）"
            style="width: 100%"
            :render-after-expand="false"
            @change="handleParentChange"
          />
        </el-form-item>
        
        <el-form-item label="科目编码" prop="code">
          <el-input 
            v-model="form.code" 
            placeholder="将根据父科目自动生成" 
            :disabled="!!form.parentId"
          />
          <div v-if="form.parentId" style="font-size: 12px; color: #909399; margin-top: 4px;">
            已根据父科目自动生成编码
          </div>
        </el-form-item>
        
        <el-form-item label="科目名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入科目名称" />
        </el-form-item>
        
        <el-form-item label="科目类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择科目类型" style="width: 100%">
            <el-option label="资产类" value="asset" />
            <el-option label="负债类" value="liability" />
            <el-option label="权益类" value="equity" />
            <el-option label="收入类" value="income" />
            <el-option label="费用类" value="expense" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="币种" prop="currency">
          <el-select v-model="form.currency" placeholder="请选择币种" style="width: 100%">
            <el-option label="人民币 (CNY)" value="CNY" />
            <el-option label="美元 (USD)" value="USD" />
            <el-option label="欧元 (EUR)" value="EUR" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import type { Account } from '@/types'
import { getAccountTree, createAccount } from '@/api/gl/accounts'

const router = useRouter()
const formRef = ref<FormInstance>()
const saving = ref(false)
const accountTree = ref<Account[]>([])

const form = reactive({
  code: '',
  name: '',
  type: '',
  parentId: null as string | number | null,
  currency: 'CNY'
})

const rules: FormRules = {
  code: [
    { required: true, message: '科目编码不能为空', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入科目名称', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择科目类型', trigger: 'change' }
  ],
  currency: [
    { required: true, message: '请选择币种', trigger: 'change' }
  ]
}

const loadAccountTree = async () => {
  try {
    const data = await getAccountTree()
    accountTree.value = data || []
  } catch (error: any) {
    ElMessage.error('加载科目列表失败')
    console.error('加载科目列表失败:', error)
  }
}

onMounted(() => {
  loadAccountTree()
})

// 查找科目
const findAccount = (accounts: Account[], id: string | number): Account | null => {
  for (const account of accounts) {
    if (account.id?.toString() === id.toString()) return account
    if (account.children) {
      const found = findAccount(account.children, id)
      if (found) return found
    }
  }
  return null
}

// 生成下一个科目编码
const generateNextCode = (parentCode: string, siblings: Account[]): string => {
  // 获取父科目的编码长度
  const parentCodeLength = parentCode.length
  
  // 找到同级的最大编码
  let maxSuffix = 0
  for (const sibling of siblings) {
    if (sibling.code && sibling.code.startsWith(parentCode) && sibling.code.length > parentCodeLength) {
      const suffix = sibling.code.substring(parentCodeLength)
      const numSuffix = parseInt(suffix, 10)
      if (!isNaN(numSuffix) && numSuffix > maxSuffix) {
        maxSuffix = numSuffix
      }
    }
  }
  
  // 生成下一个编码（父编码 + 递增的数字）
  const nextSuffix = maxSuffix + 1
  const suffixStr = nextSuffix.toString().padStart(2, '0')
  return parentCode + suffixStr
}

// 处理父科目变化
const handleParentChange = (parentId: string | number | null) => {
  if (!parentId) {
    form.code = ''
    return
  }
  
  // 查找父科目
  const parent = findAccount(accountTree.value, parentId)
  if (!parent || !parent.code) {
    form.code = ''
    return
  }
  
  // 获取所有同级科目（同一父科目下的所有子科目）
  const getSiblings = (accounts: Account[], parentId: string | number): Account[] => {
    const siblings: Account[] = []
    const traverse = (accs: Account[]) => {
      for (const acc of accs) {
        if (acc.parentId?.toString() === parentId.toString()) {
          siblings.push(acc)
        }
        if (acc.children) {
          traverse(acc.children)
        }
      }
    }
    traverse(accounts)
    return siblings
  }
  
  const siblings = getSiblings(accountTree.value, parentId)
  form.code = generateNextCode(parent.code, siblings)
  
  // 如果父科目有类型，自动设置类型
  if (parent.type && !form.type) {
    form.type = parent.type
  }
}

const handleCancel = () => {
  router.back()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    saving.value = true
    
    await createAccount({
      code: form.code,
      name: form.name,
      type: form.type,
      parentId: form.parentId || undefined,
      currency: form.currency
    })
    
    ElMessage.success('新增科目成功')
    router.push('/gl/accounts')
  } catch (error: any) {
    if (error !== false) { // 表单验证失败时error为false
      ElMessage.error(error.message || '新增科目失败')
      console.error('新增科目失败:', error)
    }
  } finally {
    saving.value = false
  }
}
</script>

<style lang="scss" scoped>
.account-new-page {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    
    h3 {
      margin: 0 0 4px;
      font-size: 18px;
      font-weight: 600;
    }
    
    .subtitle {
      margin: 0;
      font-size: 14px;
      color: #909399;
    }
    
    .actions {
      display: flex;
      gap: 12px;
    }
  }
}
</style>


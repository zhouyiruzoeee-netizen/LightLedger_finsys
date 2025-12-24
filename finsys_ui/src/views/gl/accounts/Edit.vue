<template>
  <div class="account-edit-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>编辑科目</h3>
            <p class="subtitle">科目编码: {{ account?.code }}</p>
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
        v-loading="loading"
      >
        <el-form-item label="科目编码" prop="code">
          <el-input v-model="form.code" placeholder="请输入科目编码" />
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
        
        <el-form-item label="上级科目">
          <el-tree-select
            v-model="form.parentId"
            :data="accountTree"
            :props="{ children: 'children', label: 'name', value: 'id' }"
            check-strictly
            placeholder="请选择上级科目（可选）"
            style="width: 100%"
            :render-after-expand="false"
          />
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
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import type { Account } from '@/types'
import { getAccountTree, updateAccount } from '@/api/gl/accounts'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const saving = ref(false)
const loading = ref(false)
const account = ref<Account | null>(null)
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
    { required: true, message: '请输入科目编码', trigger: 'blur' }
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

const loadAccount = async () => {
  const accountId = route.params.id as string
  if (!accountId) {
    ElMessage.error('科目ID不存在')
    router.back()
    return
  }

  try {
    loading.value = true
    const tree = await getAccountTree()
    
    // 在科目树中查找对应的科目
    const findAccount = (accounts: Account[], id: string): Account | null => {
      for (const acc of accounts) {
        if (acc.id?.toString() === id) return acc
        if (acc.children) {
          const found = findAccount(acc.children, id)
          if (found) return found
        }
      }
      return null
    }
    
    const found = findAccount(tree || [], accountId)
    
    if (!found) {
      ElMessage.error('科目不存在')
      router.back()
      return
    }

    account.value = found
    Object.assign(form, {
      code: found.code || '',
      name: found.name || '',
      type: found.type || '',
      parentId: found.parentId || null,
      currency: found.currency || 'CNY'
    })
  } catch (error: any) {
    ElMessage.error('加载科目信息失败')
    console.error('加载科目信息失败:', error)
    router.back()
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadAccountTree()
  await loadAccount()
})

const handleCancel = () => {
  router.back()
}

const handleSubmit = async () => {
  if (!formRef.value || !account.value?.id) return
  
  try {
    await formRef.value.validate()
    saving.value = true
    
    await updateAccount(account.value.id, {
      code: form.code,
      name: form.name,
      type: form.type,
      parentId: form.parentId || undefined,
      currency: form.currency
    })
    
    ElMessage.success('编辑科目成功')
    router.push('/gl/accounts')
  } catch (error: any) {
    if (error !== false) { // 表单验证失败时error为false
      ElMessage.error(error.message || '编辑科目失败')
      console.error('编辑科目失败:', error)
    }
  } finally {
    saving.value = false
  }
}
</script>

<style lang="scss" scoped>
.account-edit-page {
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


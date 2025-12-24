<template>
  <div class="journal-entry-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>{{ isEditMode ? '编辑分录' : '做分录' }}</h3>
            <p class="subtitle">{{ isEditMode ? '编辑会计凭证，保持借贷平衡' : '录入会计凭证，保持借贷平衡' }}</p>
          </div>
        </div>
      </template>
      
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="日期" prop="date">
              <el-date-picker
                v-model="formData.date"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
                format="YYYY/MM/DD"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          
          <el-col :span="8">
            <el-form-item label="参考号" prop="reference">
              <el-input v-model="formData.reference" placeholder="JE-2025-1218" />
            </el-form-item>
          </el-col>
          
          <el-col :span="8">
            <el-form-item label="币种" prop="currency">
              <el-select v-model="formData.currency" placeholder="选择币种" style="width: 100%">
                <el-option label="人民币 (CNY)" value="CNY" />
                <el-option label="美元 (USD)" value="USD" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="摘要">
          <el-input
            v-model="formData.description"
            placeholder="简要描述本次交易..."
            type="textarea"
            :rows="2"
          />
        </el-form-item>
        
        <el-divider content-position="left">会计科目</el-divider>
        
        <div class="journal-items">
          <el-table :data="formData.items" border style="width: 100%">
            <el-table-column label="会计科目" min-width="200">
              <template #default="{ row, $index }">
                <el-select
                  v-model="row.accountId"
                  placeholder="选择科目..."
                  filterable
                  :loading="loadingAccounts"
                  @change="handleAccountChange($index)"
                  style="width: 100%"
                >
                  <el-option
                    v-for="account in flattenedAccounts"
                    :key="account.id"
                    :label="`${account.code} - ${account.name}`"
                    :value="String(account.id)"
                  />
                </el-select>
              </template>
            </el-table-column>
            
            <el-table-column label="摘要" width="180">
              <template #default="{ row }">
                <el-input v-model="row.description" placeholder="描述..." />
              </template>
            </el-table-column>
            
            <el-table-column label="借方" width="140" align="right">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.debit"
                  :precision="2"
                  :step="100"
                  :min="0"
                  controls-position="right"
                  style="width: 100%"
                  @change="handleAmountChange"
                />
              </template>
            </el-table-column>
            
            <el-table-column label="贷方" width="140" align="right">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.credit"
                  :precision="2"
                  :step="100"
                  :min="0"
                  controls-position="right"
                  style="width: 100%"
                  @change="handleAmountChange"
                />
              </template>
            </el-table-column>
            
            <el-table-column label="税率" width="120">
              <template #default="{ row }">
                <el-select v-model="row.taxRate" style="width: 100%">
                  <el-option label="无" :value="0" />
                  <el-option label="13%" :value="13" />
                  <el-option label="9%" :value="9" />
                  <el-option label="6%" :value="6" />
                </el-select>
              </template>
            </el-table-column>
            
            <el-table-column label="部门" width="120">
              <template #default="{ row }">
                <el-select v-model="row.department" placeholder="可选" style="width: 100%">
                  <el-option label="销售部" value="销售部" />
                  <el-option label="技术部" value="技术部" />
                  <el-option label="行政部" value="行政部" />
                </el-select>
              </template>
            </el-table-column>
            
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{ $index }">
                <el-button
                  type="danger"
                  icon="Delete"
                  link
                  @click="handleRemoveItem($index)"
                />
              </template>
            </el-table-column>
          </el-table>
          
          <div class="items-actions">
            <el-button icon="Plus" @click="handleAddItem">添加分录</el-button>
          </div>
          
          <div class="balance-summary">
            <div class="balance-item">
              <span class="label">小计:</span>
              <span class="value">¥{{ formatNumber(totalDebit) }}</span>
            </div>
            <div class="balance-item">
              <span class="label">小计:</span>
              <span class="value">¥{{ formatNumber(totalCredit) }}</span>
            </div>
          </div>
          
          <el-alert
            v-if="!isBalanced"
            title="借贷不平衡！请检查金额输入"
            type="error"
            :closable="false"
            show-icon
            style="margin-top: 16px"
          >
            <template #default>
              <div>每笔凭证必须保持借方=贷方（借方合计-贷方合计）</div>
              <div>至少需要两条分录，且借方与贷方需平衡</div>
            </template>
          </el-alert>
          
          <div v-if="isBalanced" class="balance-tip">
            <el-icon color="#67c23a"><CircleCheck /></el-icon>
            <span>借贷平衡</span>
          </div>
        </div>
        
        <el-divider content-position="left">附件</el-divider>
        
        <el-form-item label="上传发票/合同">
          <el-upload
            action="#"
            :auto-upload="false"
            list-type="picture"
          >
            <el-button icon="Upload">点击上传</el-button>
          </el-upload>
        </el-form-item>
        
        <div class="form-footer">
          <el-alert
            title="提示"
            type="info"
            :closable="false"
            style="margin-bottom: 16px"
          >
            <ul style="margin: 0; padding-left: 20px">
              <li>保存草稿后可以继续编辑，提交过账后将自动生成凭证记录</li>
              <li>上传相关凭证片段件后便于后续对账和审计</li>
            </ul>
          </el-alert>
          
          <div class="action-buttons">
            <el-button @click="handleCancel">取消</el-button>
            <el-button @click="handleSaveDraft">保存草稿</el-button>
            <el-button type="primary" :disabled="!isBalanced" @click="handleSubmit">
              提交过账
            </el-button>
          </div>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import type { JournalEntry, JournalEntryItem } from '@/types'
import { CircleCheck } from '@element-plus/icons-vue'
import { getFlatAccounts, type Account } from '@/api/gl/accounts'
import { getJournalById, updateJournal, createJournal } from '@/api/gl/journals'

const router = useRouter()
const route = useRoute()
const formRef = ref<FormInstance>()
const loadingAccounts = ref(false)
const loadingTransaction = ref(false)
const isEditMode = ref(false)
const transactionId = ref<string | null>(null)

const formData = ref<JournalEntry>({
  id: '',
  date: new Date().toISOString().split('T')[0],
  reference: `JE-2025-${Date.now()}`,
  currency: 'CNY',
  description: '',
  items: [
    { accountId: '', description: '', debit: 0, credit: 0, taxRate: 0 },
    { accountId: '', description: '', debit: 0, credit: 0, taxRate: 0 }
  ],
  status: 'draft'
})

const formRules: FormRules = {
  date: [{ required: true, message: '请选择日期', trigger: 'change' }],
  reference: [{ required: true, message: '请输入参考号', trigger: 'blur' }],
  currency: [{ required: true, message: '请选择币种', trigger: 'change' }]
}

// 扁平化科目列表，用于下拉选择
const flattenedAccounts = ref<Account[]>([])

const loadAccounts = async () => {
  try {
    loadingAccounts.value = true
    const data = await getFlatAccounts()
    flattenedAccounts.value = data || []
  } catch (error: any) {
    ElMessage.error('加载科目列表失败')
    console.error('加载科目列表失败:', error)
    flattenedAccounts.value = []
  } finally {
    loadingAccounts.value = false
  }
}

onMounted(async () => {
  await loadAccounts()
  
  // 检查是否是编辑模式
  const transactionIdParam = route.query.transactionId as string
  if (transactionIdParam) {
    transactionId.value = transactionIdParam
    isEditMode.value = true
    await loadTransaction(transactionIdParam)
  } else {
    // 检查是否有预设数据
    loadPresetData()
  }
})

const loadTransaction = async (id: string) => {
  try {
    loadingTransaction.value = true
    const transaction = await getJournalById(id)
    
    // 转换数据格式
    formData.value = {
      id: transaction.id.toString(),
      date: transaction.date,
      reference: transaction.reference,
      currency: transaction.currency || 'CNY',
      description: transaction.description || '',
      status: transaction.status || 'draft',
      items: (transaction.items || []).map((item: any) => {
        // 查找对应的科目信息，确保显示正确
        const account = flattenedAccounts.value.find(a => String(a.id) === String(item.accountId))
        return {
          accountId: String(item.accountId),
          description: item.description || '',
          debit: Number(item.debit || 0),
          credit: Number(item.credit || 0),
          taxRate: Number(item.taxRate || 0),
          accountCode: account?.code || item.accountCode,
          accountName: account?.name || item.accountName
        }
      })
    }
    
    // 如果items为空，至少添加两行
    if (formData.value.items.length === 0) {
      formData.value.items = [
        { accountId: '', description: '', debit: 0, credit: 0, taxRate: 0 },
        { accountId: '', description: '', debit: 0, credit: 0, taxRate: 0 }
      ]
    }
  } catch (error: any) {
    ElMessage.error('加载交易记录失败')
    console.error('加载交易记录失败:', error)
  } finally {
    loadingTransaction.value = false
  }
}

// 从路由参数加载预设数据
const loadPresetData = () => {
  const presetData = route.query.presetData as string
  if (presetData) {
    try {
      const data = JSON.parse(decodeURIComponent(presetData))
      
      // 使用预设数据填充表单
      formData.value = {
        id: '',
        date: new Date().toISOString().split('T')[0],
        reference: `JE-2025-${Date.now()}`,
        currency: 'CNY',
        description: data.description || '',
        status: 'draft',
        items: data.items || [
          { accountId: '', description: '', debit: 0, credit: 0, taxRate: 0 },
          { accountId: '', description: '', debit: 0, credit: 0, taxRate: 0 }
        ]
      }
    } catch (error) {
      console.error('解析预设数据失败:', error)
    }
  }
}

const totalDebit = computed(() => {
  return formData.value.items.reduce((sum, item) => sum + (item.debit || 0), 0)
})

const totalCredit = computed(() => {
  return formData.value.items.reduce((sum, item) => sum + (item.credit || 0), 0)
})

const isBalanced = computed(() => {
  return (
    formData.value.items.length >= 2 &&
    totalDebit.value > 0 &&
    totalCredit.value > 0 &&
    Math.abs(totalDebit.value - totalCredit.value) < 0.01
  )
})

const formatNumber = (num: number) => {
  return num.toFixed(2)
}

const handleAccountChange = (index: number) => {
  const item = formData.value.items[index]
  const account = flattenedAccounts.value.find(a => String(a.id) === String(item.accountId))
  if (account) {
    item.accountCode = account.code
    item.accountName = account.name
  }
}

const handleAmountChange = () => {
  // Trigger balance check
}

const handleAddItem = () => {
  formData.value.items.push({
    accountId: '',
    description: '',
    debit: 0,
    credit: 0,
    taxRate: 0
  })
}

const handleRemoveItem = (index: number) => {
  if (formData.value.items.length > 2) {
    formData.value.items.splice(index, 1)
  } else {
    ElMessage.warning('至少需要保留两条分录')
  }
}

const handleCancel = () => {
  router.back()
}

const handleSaveDraft = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    if (!isBalanced.value) {
      ElMessage.error('借贷不平衡，无法保存')
      return
    }
    
    try {
      // 编辑模式下保持原有状态，新建时使用 draft
      const status = isEditMode.value && formData.value.status 
        ? formData.value.status 
        : 'draft'
      
      const journalData = {
        date: formData.value.date,
        reference: formData.value.reference,
        description: formData.value.description,
        currency: formData.value.currency,
        status: status,
        items: formData.value.items.map(item => ({
          accountId: Number(item.accountId),
          description: item.description,
          debit: item.debit,
          credit: item.credit,
          taxRate: item.taxRate || 0,
          department: ''
        }))
      }
      
      if (isEditMode.value && transactionId.value) {
        await updateJournal(transactionId.value, journalData)
        ElMessage.success('分录已更新')
      } else {
        await createJournal(journalData)
        ElMessage.success('草稿已保存')
      }
      router.push('/gl/accounts')
    } catch (error: any) {
      ElMessage.error(error.message || '保存失败')
      console.error('保存失败:', error)
    }
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  if (!isBalanced.value) {
    ElMessage.error('借贷不平衡，无法提交')
    return
  }
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      // 编辑模式下，如果原状态是 posted，提交后仍保持 posted；否则设为 pending
      // 新建时设为 pending
      let status = 'pending'
      if (isEditMode.value && formData.value.status === 'posted') {
        status = 'posted'  // 已过账的分录编辑后提交，仍保持已过账状态
      }
      
      const journalData = {
        date: formData.value.date,
        reference: formData.value.reference,
        description: formData.value.description,
        currency: formData.value.currency,
        status: status,
        items: formData.value.items.map(item => ({
          accountId: Number(item.accountId),
          description: item.description,
          debit: item.debit,
          credit: item.credit,
          taxRate: item.taxRate || 0,
          department: ''
        }))
      }
      
      if (isEditMode.value && transactionId.value) {
        await updateJournal(transactionId.value, journalData)
        ElMessage.success('凭证已更新')
      } else {
        await createJournal(journalData)
        ElMessage.success('凭证已提交，等待过账')
      }
      router.push('/gl/accounts')
    } catch (error: any) {
      ElMessage.error(error.message || '提交失败')
      console.error('提交失败:', error)
    }
  })
}
</script>

<style lang="scss" scoped>
.journal-entry-page {
  .card-header {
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
  }
  
  .journal-items {
    .items-actions {
      margin-top: 12px;
    }
    
    .balance-summary {
      display: flex;
      justify-content: flex-end;
      gap: 140px;
      margin-top: 12px;
      padding: 12px 16px;
      background: #f5f7fa;
      border-radius: 4px;
      
      .balance-item {
        .label {
          margin-right: 8px;
          color: #606266;
        }
        
        .value {
          font-size: 16px;
          font-weight: 600;
          color: #303133;
        }
      }
    }
    
    .balance-tip {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      margin-top: 16px;
      padding: 12px;
      background: #f0f9ff;
      border: 1px solid #b3e0ff;
      border-radius: 4px;
      color: #67c23a;
      font-weight: 500;
    }
  }
  
  .form-footer {
    margin-top: 24px;
    
    .action-buttons {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
    }
  }
}
</style>

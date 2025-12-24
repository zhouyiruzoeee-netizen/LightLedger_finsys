<template>
  <div class="income-expense-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>收支管理</h3>
            <p class="subtitle">选择账单或发票，创建收支记录</p>
          </div>
        </div>
      </template>

      <!-- 类型选择 -->
      <div class="type-selector">
        <el-radio-group v-model="formData.sourceType" @change="handleSourceTypeChange" size="large">
          <el-radio-button label="bill">账单</el-radio-button>
          <el-radio-button label="invoice">发票</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 发票/账单列表 -->
      <div class="source-list-section">
        <el-divider content-position="left">
          {{ formData.sourceType === 'bill' ? '账单列表' : '发票列表' }}
        </el-divider>
        
        <el-table
          :data="sourceList"
          v-loading="loadingSource"
          ref="tableRef"
          @selection-change="handleSelectionChange"
          style="width: 100%"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column type="index" label="序号" width="60" />
          <el-table-column 
            :label="formData.sourceType === 'bill' ? '账单编号' : '发票编号'" 
            prop="billNo"
            width="180"
          >
            <template #default="{ row }">
              {{ row.billNo || row.invoiceNo }}
            </template>
          </el-table-column>
          <el-table-column 
            :label="formData.sourceType === 'bill' ? '供应商' : '客户'" 
            prop="vendorName"
            min-width="150"
          >
            <template #default="{ row }">
              {{ row.vendorName || row.customerName || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="到期日期" width="120">
            <template #default="{ row }">
              {{ row.dueDate || row.date || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="总金额" width="150" align="right">
            <template #default="{ row }">
              ¥{{ formatNumber(row.totalAmount || 0) }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusTagType(row.status)">
                {{ getStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        
        <el-empty v-if="!loadingSource && sourceList.length === 0" description="暂无数据" />
      </div>

      <!-- 表单部分 -->
      <el-form
        v-if="selectedSources.length > 0"
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        style="margin-top: 20px;"
      >

        <el-divider content-position="left">入账信息</el-divider>

        <div class="source-info">
          <el-alert
            :title="`已选择 ${selectedCount} 笔单据，合计金额：¥${formatNumber(totalAmount)}`"
            type="info"
            :closable="false"
            style="margin-bottom: 16px;"
          />
          <el-table :data="selectedSourcesWithAccountInfo" border style="width: 100%">
            <el-table-column label="单据编号" width="180">
              <template #default="{ row }">
                {{ row.billNo || row.invoiceNo }}
              </template>
            </el-table-column>
            <el-table-column :label="formData.sourceType === 'bill' ? '供应商' : '客户'" min-width="150">
              <template #default="{ row }">
                {{ row.vendorName || row.customerName }}
              </template>
            </el-table-column>
            <el-table-column label="入账科目" min-width="200">
              <template #default="{ row }">
                {{ getAccountNameByCode(row.accountCode) }}
              </template>
            </el-table-column>
            <el-table-column label="到期日期" width="120">
              <template #default="{ row }">
                {{ row.dueDate || row.date || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="金额" width="150" align="right">
              <template #default="{ row }">
                ¥{{ formatNumber(row.totalAmount || 0) }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)" size="small">
                  {{ getStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div class="total-amount" style="text-align: right; margin-top: 16px; font-size: 16px; font-weight: 600;">
            合计金额：¥{{ formatNumber(totalAmount) }}
          </div>
        </div>

        <el-divider content-position="left">
          <span>转账信息</span>
          <el-button 
            type="primary" 
            size="small" 
            icon="Plus" 
            @click="addTransferItem"
            style="margin-left: 12px;"
          >
            添加转账科目
          </el-button>
        </el-divider>

        <div class="transfer-info">
          <el-table :data="formData.transferItems" border style="width: 100%">
            <el-table-column label="转账科目" min-width="300">
              <template #default="{ row }">
                <el-select
                  v-model="row.accountId"
                  placeholder="选择转账科目"
                  filterable
                  style="width: 100%"
                  :loading="loadingAccounts"
                >
                  <el-option
                    v-for="account in accounts"
                    :key="account.id"
                    :label="`${account.code} - ${account.name}`"
                    :value="account.id"
                  />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="转账金额" width="200">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.amount"
                  :precision="2"
                  :min="0"
                  controls-position="right"
                  style="width: 100%"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ $index }">
                <el-button 
                  link 
                  type="danger" 
                  @click="removeTransferItem($index)"
                  :disabled="formData.transferItems.length <= 1"
                  size="small"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <div style="margin-top: 12px;">
            <el-alert
              :title="`转账总金额：¥${formatNumber(transferTotalAmount)} / 单据总金额：¥${formatNumber(totalAmount)}`"
              :type="transferTotalAmount === totalAmount ? 'success' : 'warning'"
              :closable="false"
            >
              <template v-if="transferTotalAmount !== totalAmount">
                <span style="color: #e6a23c;">提示：转账金额应等于单据总金额</span>
              </template>
              <template v-else>
                <span style="color: #67c23a;">✓ 金额匹配</span>
              </template>
            </el-alert>
          </div>
        </div>

        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="24" style="text-align: right;">
            <el-button @click="handleCancel">取消</el-button>
            <el-button type="primary" @click="handleSubmit" :loading="submitting">确认</el-button>
          </el-col>
        </el-row>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { getBillList, getBillById } from '@/api/ap/bills'
import { getInvoiceList, getInvoiceById } from '@/api/ar/invoices'
import { getFlatAccounts } from '@/api/gl/accounts'
import { createJournal } from '@/api/gl/journals'
import type { Bill, Invoice, Account } from '@/types'

const router = useRouter()
const formRef = ref<FormInstance>()
const loadingSource = ref(false)
const loadingAccounts = ref(false)
const submitting = ref(false)
const accounts = ref<Account[]>([])
const sourceList = ref<(Bill | Invoice)[]>([])
const selectedSources = ref<(Bill | Invoice)[]>([])
const sourceLineItems = ref<any[]>([])
const tableRef = ref()

const formData = ref({
  sourceType: 'bill' as 'bill' | 'invoice',
  sourceId: '',
  transferItems: [
    {
      accountId: '',
      amount: 0
    }
  ]
})

const formRules: FormRules = {
  // 转账项的验证在提交时进行
}

// 计算选中单据的总金额
const totalAmount = computed(() => {
  return selectedSources.value.reduce((sum, source) => {
    return sum + (Number(source.totalAmount) || 0)
  }, 0)
})

// 计算选中单据的数量
const selectedCount = computed(() => {
  return selectedSources.value.length
})

// 计算转账总金额
const transferTotalAmount = computed(() => {
  return formData.value.transferItems.reduce((sum, item) => {
    return sum + (Number(item.amount) || 0)
  }, 0)
})

// 为选中的单据添加入账科目信息
const selectedSourcesWithAccountInfo = computed(() => {
  return selectedSources.value.map(source => {
    // 从 sourceLineItems 中查找对应的明细项
    const lineItem = sourceLineItems.value.find(item => 
      (formData.value.sourceType === 'bill' && item.billId === source.id) ||
      (formData.value.sourceType === 'invoice' && item.invoiceId === source.id)
    )
    
    return {
      ...source,
      accountCode: lineItem?.accountCode || ''
    }
  })
})

const formatNumber = (num: number = 0) => {
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2 })
}

// 加载科目列表
const loadAccounts = async () => {
  try {
    loadingAccounts.value = true
    const data = await getFlatAccounts()
    accounts.value = data || []
  } catch (error) {
    console.error('加载科目列表失败:', error)
  } finally {
    loadingAccounts.value = false
  }
}

// 加载账单或发票列表
const loadSourceList = async () => {
  try {
    loadingSource.value = true
    if (formData.value.sourceType === 'bill') {
      // 加载所有账单，前端过滤掉已完成的
      const result = await getBillList({ page: 1, pageSize: 1000 })
      // 显示所有未完成收支的账单：draft、pending、posted、partial（排除 paid 和 cancelled）
      sourceList.value = (result.list || []).filter((bill: any) => {
        const status = bill.status
        return status === 'draft' || 
               status === 'pending' || 
               status === 'posted' || 
               status === 'partial' ||
               status === 'overdue'
      })
    } else {
      // 加载所有发票，前端过滤掉已完成的
      const result = await getInvoiceList({ page: 1, pageSize: 1000 })
      // 显示所有未完成收支的发票：draft、pending、posted、partial（排除 paid 和 cancelled）
      sourceList.value = (result.list || []).filter((invoice: any) => {
        const status = invoice.status
        return status === 'draft' || 
               status === 'pending' || 
               status === 'posted' || 
               status === 'partial' ||
               status === 'overdue'
      })
    }
  } catch (error) {
    console.error('加载列表失败:', error)
    ElMessage.error('加载列表失败')
  } finally {
    loadingSource.value = false
  }
}

// 类型改变
const handleSourceTypeChange = () => {
  formData.value.sourceId = ''
  selectedSources.value = []
  sourceLineItems.value = []
  formData.value.transferItems = [{
    accountId: '',
    amount: 0
  }]
  // 清除表格选择
  if (tableRef.value) {
    tableRef.value.clearSelection()
  }
  loadSourceList()
}

// 表格选择变化
const handleSelectionChange = async (selection: (Bill | Invoice)[]) => {
  selectedSources.value = selection
  
  // 加载选中单据的明细项以获取入账科目信息
  sourceLineItems.value = []
  for (const source of selection) {
    try {
      let lineItems: any[] = []
      if (formData.value.sourceType === 'bill') {
        const bill = await getBillById(source.id!)
        lineItems = bill.lineItems || []
      } else {
        const invoice = await getInvoiceById(source.id!)
        lineItems = invoice.lineItems || []
      }
      
      // 将明细项添加到 sourceLineItems，并关联到对应的单据
      if (lineItems.length > 0) {
        const firstItem = lineItems[0]
        sourceLineItems.value.push({
          ...firstItem,
          billId: formData.value.sourceType === 'bill' ? source.id : undefined,
          invoiceId: formData.value.sourceType === 'invoice' ? source.id : undefined
        })
      }
    } catch (error) {
      console.error('加载单据明细失败:', error)
    }
  }
  
  // 默认第一行转账金额为选中单据的总金额
  if (formData.value.transferItems.length > 0) {
    formData.value.transferItems[0].amount = totalAmount.value
  }
}

// 添加转账项
const addTransferItem = () => {
  formData.value.transferItems.push({
    accountId: '',
    amount: 0
  })
}

// 删除转账项
const removeTransferItem = (index: number) => {
  if (formData.value.transferItems.length <= 1) {
    ElMessage.warning('至少保留一个转账科目')
    return
  }
  formData.value.transferItems.splice(index, 1)
}

// 获取状态标签类型
const getStatusTagType = (status: string) => {
  const statusMap: Record<string, any> = {
    draft: 'info',
    pending: 'warning',
    approved: '',
    posted: 'success',
    paid: 'success',
    cancelled: 'danger'
  }
  return statusMap[status] || ''
}

// 获取状态标签文本
const getStatusLabel = (status: string) => {
  const statusMap: Record<string, string> = {
    draft: '草稿',
    pending: '待审批',
    approved: '已审批',
    posted: '已过账',
    paid: '已付款',
    cancelled: '已取消'
  }
  return statusMap[status] || status
}

// 取消
const handleCancel = () => {
  router.back()
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    if (selectedSources.value.length === 0) {
      ElMessage.warning('请先选择账单或发票')
      return
    }

    // 验证转账项
    for (let i = 0; i < formData.value.transferItems.length; i++) {
      const item = formData.value.transferItems[i]
      if (!item.accountId) {
        ElMessage.warning(`请选择第 ${i + 1} 个转账科目`)
        return
      }
      if (item.amount <= 0) {
        ElMessage.warning(`第 ${i + 1} 个转账金额必须大于0`)
        return
      }
    }

    // 验证转账总金额
    if (Math.abs(transferTotalAmount.value - totalAmount.value) > 0.01) {
      ElMessage.warning('转账总金额必须等于单据总金额')
      return
    }

    try {
      submitting.value = true

      // 判断是收入还是支出
      const isIncome = formData.value.sourceType === 'invoice'
      
      // 为每个选中的单据创建交易记录
      for (const source of selectedSources.value) {
        // 加载单据明细
        let lineItems: any[] = []
        if (formData.value.sourceType === 'bill') {
          const bill = await getBillById(source.id!)
          lineItems = bill.lineItems || []
        } else {
          const invoice = await getInvoiceById(source.id!)
          lineItems = invoice.lineItems || []
        }
        
        if (lineItems.length === 0) {
          continue
        }
        
        // 获取入账科目（从第一个明细项）
        const firstItem = lineItems[0]
        if (!firstItem.accountCode) {
          continue
        }
        
        const incomeAccount = accounts.value.find(acc => acc.code === firstItem.accountCode)
        if (!incomeAccount) {
          continue
        }
        
        // 计算该单据的金额
        const sourceAmount = Number(source.totalAmount) || 0
        
        // 创建交易记录
        const reference = `${formData.value.sourceType.toUpperCase()}-${source.billNo || source.invoiceNo}-${Date.now()}`
        
        const journalData = {
          date: new Date().toISOString().split('T')[0],
          reference: reference,
          description: `${isIncome ? '收入' : '支出'} - ${source.billNo || source.invoiceNo}`,
          currency: 'CNY',
          status: 'posted',
          items: []
        }

        // 为每个转账科目创建分录
        if (isIncome) {
          // 收入交易：借：多个转账科目，贷：收入科目
          // 借方：多个转账科目
          for (const transferItem of formData.value.transferItems) {
            const transferAccount = accounts.value.find(acc => acc.id === transferItem.accountId)
            if (transferAccount && transferItem.amount > 0) {
              journalData.items.push({
                accountId: transferAccount.id,
                description: `收款 - ${transferAccount.name}`,
                debit: transferItem.amount,
                credit: 0
              })
            }
          }
          // 贷方：收入科目（总金额）
          journalData.items.push({
            accountId: incomeAccount.id,
            description: `${incomeAccount.name}`,
            debit: 0,
            credit: sourceAmount
          })
        } else {
          // 支出交易：借：费用科目，贷：多个转账科目
          // 借方：费用科目（总金额）
          journalData.items.push({
            accountId: incomeAccount.id,
            description: `${incomeAccount.name}`,
            debit: sourceAmount,
            credit: 0
          })
          // 贷方：多个转账科目
          for (const transferItem of formData.value.transferItems) {
            const transferAccount = accounts.value.find(acc => acc.id === transferItem.accountId)
            if (transferAccount && transferItem.amount > 0) {
              journalData.items.push({
                accountId: transferAccount.id,
                description: `付款 - ${transferAccount.name}`,
                debit: 0,
                credit: transferItem.amount
              })
            }
          }
        }

        await createJournal(journalData)
      }
      
      ElMessage.success(`已成功创建 ${selectedSources.value.length} 笔收支记录，共 ${formData.value.transferItems.length} 个转账科目`)
      
      // 等待一下再跳转
      setTimeout(() => {
        router.push('/gl/accounts')
      }, 500)
    } catch (error: any) {
      console.error('创建收支记录失败:', error)
      ElMessage.error(error.message || '创建收支记录失败')
    } finally {
      submitting.value = false
    }
  })
}

// 根据科目编码获取科目名称
const getAccountNameByCode = (code: string) => {
  if (!code) return '-'
  const account = accounts.value.find(acc => acc.code === code)
  return account ? account.name : code
}

onMounted(() => {
  loadAccounts()
  // 默认加载账单列表
  loadSourceList()
})
</script>

<style lang="scss" scoped>
.income-expense-page {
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
  }

  .source-info {
    margin: 16px 0;
  }

  .transfer-info {
    margin: 16px 0;
  }

  .type-selector {
    margin-bottom: 24px;
    text-align: center;
  }

  .source-list-section {
    margin-bottom: 24px;
  }

  :deep(.selected-row) {
    background-color: #ecf5ff;
  }

  .total-amount {
    color: #303133;
  }
}
</style>

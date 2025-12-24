<template>
  <div class="invoice-new-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>新建发票</h3>
            <p class="subtitle">创建新的销售发票</p>
          </div>
          <div class="header-actions">
            <el-button @click="handleCancel">取消</el-button>
            <el-button type="primary" @click="handleSave">保存草稿</el-button>
            <el-button type="success" @click="handleSubmit">提交发票</el-button>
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
            <el-form-item label="发票号" prop="billNo">
              <el-input v-model="formData.billNo" placeholder="请输入发票号" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="客户" prop="customerId">
              <el-select 
                v-model="formData.customerId" 
                placeholder="请选择客户" 
                filterable
                :loading="loadingCustomers"
                style="width: 100%"
              >
                <el-option
                  v-for="customer in customers"
                  :key="customer.id"
                  :label="`${customer.code} - ${customer.name}`"
                  :value="customer.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="开票日期" prop="createdAt">
              <el-date-picker
                v-model="formData.createdAt"
                type="date"
                placeholder="请选择开票日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="到期日期" prop="dueDate">
              <el-date-picker
                v-model="formData.dueDate"
                type="date"
                placeholder="请选择到期日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态" prop="status">
              <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="草稿" value="draft" />
                <el-option label="待处理" value="pending" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <div class="section-title">发票项目</div>
        <el-table :data="formData.lineItems" border style="width: 100%; margin-top: 16px;">
          <el-table-column label="项目描述" width="300">
            <template #default="{ row }">
              <el-input v-model="row.description" placeholder="请输入项目描述" />
            </template>
          </el-table-column>
          <el-table-column label="数量" width="120">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="1" controls-position="right" style="width: 100%" />
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120">
            <template #default="{ row }">
              <el-input-number v-model="row.unitPrice" :precision="2" :step="1" controls-position="right" style="width: 100%" />
            </template>
          </el-table-column>
          <el-table-column label="收入科目" width="200">
            <template #default="{ row }">
              <el-select
                v-model="row.accountCode"
                placeholder="选择收入科目"
                filterable
                style="width: 100%"
              >
                <el-option
                  v-for="account in incomeAccounts"
                  :key="account.id"
                  :label="`${account.code} - ${account.name}`"
                  :value="account.code"
                />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="120" align="right">
            <template #default="{ row }">
              ¥{{ formatNumber(row.quantity * row.unitPrice) }}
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

        <div class="items-actions" style="margin-top: 16px;">
          <el-button icon="Plus" @click="handleAddItem">添加项目</el-button>
        </div>

        <div class="summary-section" style="margin-top: 24px; padding: 16px; background: #f5f7fa; border-radius: 4px;">
          <div style="display: flex; justify-content: flex-end; gap: 20px;">
            <div>
              <span style="color: #606266;">总计:</span>
              <span style="font-size: 18px; font-weight: 600; margin-left: 8px;">
                ¥{{ formatNumber(totalAmount) }}
              </span>
            </div>
          </div>
        </div>

        <div class="form-footer" style="margin-top: 24px; display: flex; justify-content: flex-end; gap: 12px;">
          <el-button @click="handleCancel">取消</el-button>
          <el-button type="primary" @click="handleSave">保存草稿</el-button>
          <el-button type="success" @click="handleSubmit">提交发票</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { createInvoice } from '@/api/ar/invoices'
import { getFlatAccounts } from '@/api/gl/accounts'
import { getCustomerList } from '@/api/ar/customers'
import type { InvoiceLineItem, Account, Customer } from '@/types'

const router = useRouter()
const formRef = ref<FormInstance>()
const accounts = ref<Account[]>([])
const customers = ref<Customer[]>([])
const loadingAccounts = ref(false)
const loadingCustomers = ref(false)

const formData = ref({
  billNo: 'INV-' + new Date().getFullYear() + (new Date().getMonth() + 1).toString().padStart(2, '0') + '-' + Date.now().toString().slice(-4),
  customerId: '',
  customerName: '',
  createdAt: new Date().toISOString().split('T')[0],
  dueDate: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0], // 默认30天后到期
  status: 'draft' as 'draft' | 'pending' | 'partial' | 'paid' | 'overdue',
  lineItems: [
    {
      description: '',
      quantity: 1,
      unitPrice: 0,
      amount: 0,
      accountCode: ''
    }
  ] as InvoiceLineItem[]
})

// 过滤出收入类科目
const incomeAccounts = computed(() => {
  return accounts.value.filter(acc => acc.type === 'income')
})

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

// 加载客户列表
const loadCustomers = async () => {
  try {
    loadingCustomers.value = true
    const result = await getCustomerList({ page: 1, pageSize: 1000, status: 'active' })
    customers.value = result.list || []
  } catch (error) {
    console.error('加载客户列表失败:', error)
    ElMessage.error('加载客户列表失败')
  } finally {
    loadingCustomers.value = false
  }
}

onMounted(() => {
  loadAccounts()
  loadCustomers()
})

const formRules: FormRules = {
  billNo: [{ required: true, message: '请输入发票号', trigger: 'blur' }],
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  createdAt: [{ required: true, message: '请选择开票日期', trigger: 'change' }],
  dueDate: [{ required: true, message: '请选择到期日期', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// 计算总金额
const totalAmount = computed(() => {
  return formData.value.lineItems.reduce((sum, item) => sum + (item.quantity * item.unitPrice), 0)
})

// 格式化数字
const formatNumber = (num: number = 0) => {
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2 })
}

// 添加项目
const handleAddItem = () => {
  formData.value.lineItems.push({
    description: '',
    quantity: 1,
    unitPrice: 0,
    amount: 0,
    accountCode: ''
  })
}

// 移除项目
const handleRemoveItem = (index: number) => {
  if (formData.value.lineItems.length > 1) {
    formData.value.lineItems.splice(index, 1)
  } else {
    ElMessage.warning('至少需要保留一个项目')
  }
}

// 取消新建
const handleCancel = () => {
  router.back()
}

// 保存草稿
const handleSave = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const dataToSubmit = {
          ...formData.value,
          // 计算每个项目的金额
          lineItems: formData.value.lineItems.map(item => ({
            ...item,
            amount: item.quantity * item.unitPrice
          })),
          // 总金额计算
          totalAmount: totalAmount.value
        }

        await createInvoice(dataToSubmit)
        ElMessage.success('发票草稿保存成功')
        router.push('/ar/invoices')
      } catch (error) {
        ElMessage.error('保存发票失败')
        console.error('保存发票失败:', error)
      }
    }
  })
}

// 提交发票
const handleSubmit = async () => {
  if (!formRef.value) return

  // 设置状态为待处理
  formData.value.status = 'pending'

  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const dataToSubmit = {
          ...formData.value,
          // 计算每个项目的金额
          lineItems: formData.value.lineItems.map(item => ({
            ...item,
            amount: item.quantity * item.unitPrice
          })),
          // 总金额计算
          totalAmount: totalAmount.value
        }

        await createInvoice(dataToSubmit)
        ElMessage.success('发票提交成功')
        router.push('/ar/invoices')
      } catch (error) {
        ElMessage.error('提交发票失败')
        console.error('提交发票失败:', error)
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.invoice-new-page {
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

    .header-actions {
      display: flex;
      gap: 12px;
    }
  }

  .section-title {
    font-size: 16px;
    font-weight: 600;
    margin: 24px 0 16px;
    color: #303133;
  }
}
</style>
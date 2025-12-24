<template>
  <div class="invoice-edit-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>编辑发票</h3>
            <p class="subtitle">修改发票信息</p>
          </div>
          <div class="header-actions">
            <el-button @click="handleCancel">取消</el-button>
            <el-button type="primary" @click="handleSave">保存</el-button>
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

        <div class="form-footer" style="margin-top: 24px;">
          <el-button @click="handleCancel">取消</el-button>
          <el-button type="primary" @click="handleSave">保存</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { getInvoiceById, updateInvoice } from '@/api/ar/invoices'
import { getFlatAccounts } from '@/api/gl/accounts'
import { getCustomerList } from '@/api/ar/customers'
import type { Invoice, InvoiceLineItem, Account, Customer } from '@/types'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const accounts = ref<Account[]>([])
const customers = ref<Customer[]>([])
const loadingAccounts = ref(false)
const loadingCustomers = ref(false)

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

// 过滤出收入类科目
const incomeAccounts = computed(() => {
  return accounts.value.filter(acc => acc.type === 'income')
})

const formData = ref({
  id: '',
  billNo: '',
  customerId: '',
  customerName: '',
  createdAt: '',
  dueDate: '',
  status: 'draft' as 'draft' | 'pending' | 'partial' | 'paid' | 'overdue',
  lineItems: [] as InvoiceLineItem[]
})

const formRules: FormRules = {
  billNo: [{ required: true, message: '请输入发票号', trigger: 'blur' }],
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  createdAt: [{ required: true, message: '请选择开票日期', trigger: 'change' }],
  dueDate: [{ required: true, message: '请选择到期日期', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// 格式化数字
const formatNumber = (num: number = 0) => {
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2 })
}

// 加载发票详情
const loadInvoice = async () => {
  try {
    const id = route.params.id
    const data = await getInvoiceById(id)
    formData.value = {
      id: data.id,
      billNo: data.billNo || data.invoiceNo || '',
      customerId: String(data.customerId || data.vendorId || ''),
      customerName: data.customerName || data.vendorName || '',
      createdAt: data.createdAt || '',
      dueDate: data.dueDate || '',
      status: data.status,
      lineItems: data.lineItems?.map(item => ({
        ...item,
        accountCode: item.accountCode || ''
      })) || []
    }
  } catch (error) {
    ElMessage.error('加载发票详情失败')
    console.error('加载发票详情失败:', error)
  }
}

onMounted(() => {
  loadInvoice()
  loadAccounts()
  loadCustomers()
})

// 添加项目
const handleAddItem = () => {
  formData.value.lineItems.push({
    description: '',
    quantity: 1,
    unitPrice: 0,
    amount: 0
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

// 取消编辑
const handleCancel = () => {
  router.back()
}

// 保存发票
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
          totalAmount: formData.value.lineItems.reduce((sum, item) => sum + (item.quantity * item.unitPrice), 0)
        }

        await updateInvoice(formData.value.id, dataToSubmit)
        ElMessage.success('发票保存成功')
        router.push('/ar/invoices')
      } catch (error) {
        ElMessage.error('保存发票失败')
        console.error('保存发票失败:', error)
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.invoice-edit-page {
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
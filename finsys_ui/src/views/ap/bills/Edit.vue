<template>
  <div class="bill-edit-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>编辑采购账单</h3>
            <p class="subtitle">账单编号: {{ bill.billNo }}</p>
          </div>
          <div class="actions">
            <el-button @click="handleCancel">取消</el-button>
            <el-button type="primary" @click="handleSaveDraft">保存草稿</el-button>
            <el-button type="success" @click="handleSubmit">提交过账</el-button>
          </div>
        </div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商" prop="vendorId">
              <el-select 
                v-model="form.vendorId" 
                placeholder="请选择供应商"
                filterable
                :loading="loadingVendors"
                style="width: 100%"
              >
                <el-option
                  v-for="vendor in vendors"
                  :key="vendor.id"
                  :label="`${vendor.code} - ${vendor.name}`"
                  :value="vendor.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="账单日期" prop="billDate">
              <el-date-picker
                v-model="form.billDate"
                type="date"
                placeholder="请选择账单日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="到期日期" prop="dueDate">
              <el-date-picker
                v-model="form.dueDate"
                type="date"
                placeholder="请选择到期日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="账单编号" prop="billNo">
              <el-input v-model="form.billNo" placeholder="请输入账单编号" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 明细行 -->
        <el-divider content-position="left">账单明细</el-divider>
        
        <el-table :data="form.items" style="width: 100%">
          <el-table-column label="描述" width="250">
            <template #default="{ row, $index }">
              <el-input v-model="row.description" placeholder="请输入描述" />
            </template>
          </el-table-column>
          
          <el-table-column label="数量" width="100">
            <template #default="{ row, $index }">
              <el-input-number v-model="row.quantity" :min="1" />
            </template>
          </el-table-column>
          
          <el-table-column label="单价" width="120">
            <template #default="{ row, $index }">
              <el-input-number v-model="row.price" :precision="2" :step="0.1" />
            </template>
          </el-table-column>
          
          <el-table-column label="税率%" width="100">
            <template #default="{ row, $index }">
              <el-select v-model="row.taxRate">
                <el-option label="0%" :value="0" />
                <el-option label="6%" :value="6" />
                <el-option label="9%" :value="9" />
                <el-option label="13%" :value="13" />
              </el-select>
            </template>
          </el-table-column>
          
          <el-table-column label="费用科目" width="200">
            <template #default="{ row, $index }">
              <el-select 
                v-model="row.accountCode" 
                placeholder="选择费用科目"
                filterable
                :loading="loadingAccounts"
                style="width: 100%"
              >
                <el-option
                  v-for="account in expenseAccounts"
                  :key="account.id"
                  :label="`${account.code} - ${account.name}`"
                  :value="account.code"
                />
              </el-select>
            </template>
          </el-table-column>
          
          <el-table-column label="金额" width="120" align="right">
            <template #default="{ row }">
              ¥{{ ((row.quantity || 0) * (row.price || 0)).toFixed(2) }}
            </template>
          </el-table-column>
          
          <el-table-column label="操作" width="80">
            <template #default="{ $index }">
              <el-button link type="danger" @click="removeItem($index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <div class="mt-3">
          <el-button type="primary" icon="Plus" @click="addItem">添加行</el-button>
        </div>
        
        <!-- 总计 -->
        <el-row justify="end" class="mt-5">
          <el-col :span="6">
            <div class="summary">
              <div class="summary-item">
                <span>小计:</span>
                <span>¥{{ subtotal.toFixed(2) }}</span>
              </div>
              <div class="summary-item">
                <span>税额:</span>
                <span>¥{{ tax.toFixed(2) }}</span>
              </div>
              <div class="summary-item total">
                <span>总计:</span>
                <span>¥{{ total.toFixed(2) }}</span>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getBillById, updateBill } from '@/api/ap/bills'
import { getVendorList } from '@/api/ap/vendors'
import { getFlatAccounts } from '@/api/gl/accounts'
import type { Vendor, Account, Bill } from '@/types'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const vendors = ref<Vendor[]>([])
const accounts = ref<Account[]>([])
const loadingVendors = ref(false)
const loadingAccounts = ref(false)
const loading = ref(false)

const bill = ref<Bill>({
  id: '',
  billNo: '',
  vendorId: '',
  vendorName: '',
  dueDate: '',
  status: 'draft',
  totalAmount: 0,
  paidAmount: 0,
  unpaidAmount: 0,
  lineItems: []
})

const form = reactive({
  vendorId: '',
  billDate: '',
  dueDate: '',
  billNo: '',
  items: [
    {
      description: '',
      quantity: 1,
      price: 0,
      taxRate: 13,
      accountCode: ''
    }
  ]
})

const rules = {
  vendorId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  billDate: [{ required: true, message: '请选择账单日期', trigger: 'change' }]
}

// 过滤出费用类科目
const expenseAccounts = computed(() => {
  return accounts.value.filter(acc => acc.type === 'expense')
})

// 加载供应商列表
const loadVendors = async () => {
  try {
    loadingVendors.value = true
    const result = await getVendorList({ page: 1, pageSize: 1000, status: 'active' })
    vendors.value = result.list || []
  } catch (error) {
    console.error('加载供应商列表失败:', error)
    ElMessage.error('加载供应商列表失败')
  } finally {
    loadingVendors.value = false
  }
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

// 加载账单详情
const loadBill = async () => {
  try {
    loading.value = true
    const billId = route.params.id as string
    const data = await getBillById(billId)
    
    bill.value = data
    Object.assign(form, {
      vendorId: String(data.vendorId || ''),
      billDate: data.createdAt || '',
      dueDate: data.dueDate || '',
      billNo: data.billNo || '',
      items: (data.lineItems || []).map((item: any) => ({
        description: item.description || '',
        quantity: item.quantity || 1,
        price: item.unitPrice || 0,
        taxRate: 13,
        accountCode: item.accountCode || ''
      }))
    })
  } catch (error) {
    ElMessage.error('加载账单详情失败')
    console.error('加载账单详情失败:', error)
    router.back()
  } finally {
    loading.value = false
  }
}

// 计算小计
const subtotal = computed(() => {
  return form.items.reduce((sum, item) => {
    return sum + (item.quantity || 0) * (item.price || 0)
  }, 0)
})

// 计算税额
const tax = computed(() => {
  return form.items.reduce((sum, item) => {
    return sum + (item.quantity || 0) * (item.price || 0) * (item.taxRate || 0) / 100
  }, 0)
})

// 计算总计
const total = computed(() => {
  return subtotal.value + tax.value
})

onMounted(() => {
  loadBill()
  loadVendors()
  loadAccounts()
})

const addItem = () => {
  form.items.push({
    description: '',
    quantity: 1,
    price: 0,
    taxRate: 13,
    accountCode: ''
  })
}

const removeItem = (index: number) => {
  if (form.items.length <= 1) {
    ElMessage.warning('至少保留一行')
    return
  }
  form.items.splice(index, 1)
}

const handleCancel = () => {
  router.back()
}

const handleSaveDraft = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    const dataToSubmit = {
      vendorId: form.vendorId,
      billNo: form.billNo,
      dueDate: form.dueDate,
      status: 'draft',
      lineItems: form.items.map(item => ({
        description: item.description,
        quantity: item.quantity,
        unitPrice: item.price,
        amount: item.quantity * item.price,
        accountCode: item.accountCode
      }))
    }
    
    await updateBill(route.params.id as string, dataToSubmit)
    ElMessage.success('保存草稿成功')
    router.push('/ap/bills')
  } catch (error: any) {
    if (error !== false) {
      ElMessage.error(error.message || '保存草稿失败')
      console.error('保存草稿失败:', error)
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    const dataToSubmit = {
      vendorId: form.vendorId,
      billNo: form.billNo,
      dueDate: form.dueDate,
      status: 'pending',
      lineItems: form.items.map(item => ({
        description: item.description,
        quantity: item.quantity,
        unitPrice: item.price,
        amount: item.quantity * item.price,
        accountCode: item.accountCode
      }))
    }
    
    await updateBill(route.params.id as string, dataToSubmit)
    ElMessage.success('提交过账成功')
    router.push('/ap/bills')
  } catch (error: any) {
    if (error !== false) {
      ElMessage.error(error.message || '提交过账失败')
      console.error('提交过账失败:', error)
    }
  }
}
</script>

<style lang="scss" scoped>
.bill-edit-page {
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
  
  .summary {
    border-top: 1px solid #ebeef5;
    padding-top: 15px;
    
    .summary-item {
      display: flex;
      justify-content: space-between;
      margin-bottom: 10px;
      font-size: 14px;
      
      &.total {
        font-size: 16px;
        font-weight: bold;
        border-top: 1px solid #ebeef5;
        padding-top: 10px;
        margin-top: 5px;
      }
    }
  }
}
</style>
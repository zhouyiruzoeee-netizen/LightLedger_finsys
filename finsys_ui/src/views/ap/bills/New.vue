<template>
  <div class="bill-new-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>新建采购账单</h3>
            <p class="subtitle">创建新的供应商账单</p>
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
          
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="草稿" value="draft" />
                <el-option label="待付款" value="pending" />
              </el-select>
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
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getVendorList } from '@/api/ap/vendors'
import { getFlatAccounts } from '@/api/gl/accounts'
import { createBill } from '@/api/ap/bills'
import type { Vendor, Account } from '@/types'

const router = useRouter()
const formRef = ref()
const vendors = ref<Vendor[]>([])
const accounts = ref<Account[]>([])
const loadingVendors = ref(false)
const loadingAccounts = ref(false)

// 过滤出费用类科目
const expenseAccounts = computed(() => {
  return accounts.value.filter(acc => acc.type === 'expense')
})

const form = reactive({
  vendorId: '',
  billDate: new Date().toISOString().split('T')[0],
  dueDate: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
  billNo: 'BILL-' + Date.now().toString().slice(-8),
  status: 'draft',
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
  try {
    // 验证基本信息
    if (!form.vendorId) {
      ElMessage.warning('请选择供应商')
      return
    }
    
    const billData = {
      vendorId: Number(form.vendorId),
      billNo: form.billNo,
      dueDate: form.dueDate,
      status: 'draft',
      lineItems: form.items
        .filter(item => item.description || item.accountCode) // 只保存有内容的行
        .map(item => ({
          description: item.description || '',
          quantity: Number(item.quantity) || 1,
          unitPrice: Number(item.price) || 0,
          amount: (Number(item.quantity) || 1) * (Number(item.price) || 0) * (1 + (Number(item.taxRate) || 0) / 100),
          accountCode: item.accountCode || ''
        }))
    }
    
    await createBill(billData)
    ElMessage.success('保存草稿成功')
    router.push('/ap/bills')
  } catch (error: any) {
    console.error('保存草稿失败:', error)
    ElMessage.error(error.message || '保存草稿失败')
  }
}

// 加载供应商列表
const loadVendors = async () => {
  try {
    loadingVendors.value = true
    const result = await getVendorList({ pageSize: 1000 })
    vendors.value = result.list || []
  } catch (error: any) {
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
  } catch (error: any) {
    console.error('加载科目列表失败:', error)
    ElMessage.error('加载科目列表失败')
  } finally {
    loadingAccounts.value = false
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    
    // 验证必填项
    if (!form.vendorId) {
      ElMessage.warning('请选择供应商')
      return
    }
    
    if (form.items.length === 0) {
      ElMessage.warning('请至少添加一行明细')
      return
    }
    
    // 验证明细行
    for (let i = 0; i < form.items.length; i++) {
      const item = form.items[i]
      if (!item.description) {
        ElMessage.warning(`请填写第 ${i + 1} 行的描述`)
        return
      }
      if (!item.accountCode) {
        ElMessage.warning(`请选择第 ${i + 1} 行的费用科目`)
        return
      }
    }
    
    const billData = {
      vendorId: Number(form.vendorId),
      billNo: form.billNo,
      dueDate: form.dueDate,
      status: form.status,
      lineItems: form.items.map(item => ({
        description: item.description,
        quantity: Number(item.quantity),
        unitPrice: Number(item.price),
        amount: Number(item.quantity) * Number(item.price) * (1 + Number(item.taxRate) / 100),
        accountCode: item.accountCode
      }))
    }
    
    console.log('提交账单数据:', billData)
    
    await createBill(billData)
    ElMessage.success('创建账单成功')
    router.push('/ap/bills')
  } catch (error: any) {
    console.error('创建账单失败:', error)
    ElMessage.error(error.message || '创建账单失败')
  }
}

onMounted(() => {
  loadVendors()
  loadAccounts()
})
</script>

<style lang="scss" scoped>
.bill-new-page {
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
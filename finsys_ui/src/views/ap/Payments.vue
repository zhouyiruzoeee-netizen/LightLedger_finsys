<template>
  <div class="payments-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>付款处理</h3>
            <p class="subtitle">选择账单并执行付款操作</p>
          </div>
        </div>
      </template>
      
      <div class="content-layout">
        <div class="left-panel">
          <div class="filter-section">
            <h4>选择供应商</h4>
            <el-select 
              v-model="selectedVendor" 
              placeholder="全部供应商" 
              style="width: 100%"
              clearable
              @change="loadBills"
            >
              <el-option label="全部供应商" value="" />
              <el-option
                v-for="vendor in vendors"
                :key="vendor.id"
                :label="vendor.name"
                :value="String(vendor.id)"
              />
            </el-select>
          </div>
          
          <div class="filter-section">
            <h4>筛选状态</h4>
            <el-radio-group v-model="filterStatus" style="width: 100%" @change="loadBills">
              <el-radio value="">全部状态</el-radio>
              <el-radio value="pending">待付款</el-radio>
              <el-radio value="partial">部分付款</el-radio>
              <el-radio value="paid">已付款</el-radio>
            </el-radio-group>
          </div>
          
          <div class="bills-section">
            <h4>待付款账单</h4>
            <div class="pending-count">{{ pendingBills.length }} 笔账单</div>
            
            <el-scrollbar height="500px">
              <div class="bill-list" v-loading="loading">
                <div
                  v-for="bill in pendingBills"
                  :key="bill.id"
                  class="bill-item"
                  :class="{ selected: bill.id === selectedBill?.id }"
                  @click="handleSelectBill(bill)"
                >
                  <div class="bill-header">
                    <span class="bill-no">{{ bill.billNo }}</span>
                    <el-tag :type="getStatusTagType(bill.status)" size="small">
                      {{ getStatusLabel(bill.status) }}
                    </el-tag>
                  </div>
                  <div class="bill-vendor">{{ bill.vendorName }}</div>
                  <div class="bill-footer">
                    <span class="due-date">到期: {{ bill.dueDate }}</span>
                    <span class="amount">¥{{ formatNumber(bill.unpaidAmount) }}</span>
                  </div>
                </div>
                
                <el-empty v-if="pendingBills.length === 0 && !loading" description="暂无待付款账单" />
              </div>
            </el-scrollbar>
          </div>
        </div>
        
        <div class="right-panel">
          <div v-if="selectedBill" class="payment-form">
            <h4>付款信息</h4>
            
            <el-descriptions :column="1" border style="margin-bottom: 20px">
              <el-descriptions-item label="账单编号">
                {{ selectedBill.billNo }}
              </el-descriptions-item>
              <el-descriptions-item label="供应商">
                {{ selectedBill.vendorName }}
              </el-descriptions-item>
              <el-descriptions-item label="到期日期">
                {{ selectedBill.dueDate }}
              </el-descriptions-item>
              <el-descriptions-item label="账单总额">
                ¥{{ formatNumber(selectedBill.totalAmount) }}
              </el-descriptions-item>
              <el-descriptions-item label="已付金额">
                ¥{{ formatNumber(selectedBill.paidAmount || 0) }}
              </el-descriptions-item>
              <el-descriptions-item label="待付金额">
                <span style="color: #f56c6c; font-weight: bold;">
                  ¥{{ formatNumber(selectedBill.unpaidAmount) }}
                </span>
              </el-descriptions-item>
            </el-descriptions>
            
            <el-form :model="paymentForm" label-width="100px" style="margin-top: 20px">
              <el-form-item label="付款金额">
                <el-input-number
                  v-model="paymentForm.amount"
                  :min="0.01"
                  :max="selectedBill.unpaidAmount"
                  :precision="2"
                  :step="100"
                  style="width: 100%"
                />
              </el-form-item>
              
              <el-form-item label="付款日期">
                <el-date-picker
                  v-model="paymentForm.paymentDate"
                  type="date"
                  placeholder="选择付款日期"
                  style="width: 100%"
                />
              </el-form-item>
              
              <el-form-item label="付款方式">
                <el-select v-model="paymentForm.paymentMethod" style="width: 100%">
                  <el-option label="银行转账" value="bank_transfer" />
                  <el-option label="现金支付" value="cash" />
                  <el-option label="支票" value="check" />
                </el-select>
              </el-form-item>
            </el-form>
            
            <div class="action-buttons">
              <el-button @click="handleView">查看账单</el-button>
              <el-button type="primary" @click="handleConfirmPayment" :loading="submitting">
                确认付款
              </el-button>
            </div>
          </div>
          
          <el-empty v-else description="请选择账单查看详情" />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingBills, createPayment } from '@/api/ap/payments'
import { getVendorList } from '@/api/ap/vendors'
import type { Bill, Vendor } from '@/types'

const router = useRouter()
const selectedVendor = ref<string>('')
const filterStatus = ref<string>('')
const selectedBill = ref<Bill | null>(null)
const loading = ref(false)
const submitting = ref(false)
const vendors = ref<Vendor[]>([])
const pendingBills = ref<Bill[]>([])

const paymentForm = ref({
  amount: 0,
  paymentDate: new Date().toISOString().split('T')[0],
  paymentMethod: 'bank_transfer'
})

// 加载供应商列表
const loadVendors = async () => {
  try {
    const result = await getVendorList({ pageSize: 1000 })
    vendors.value = result.list || []
  } catch (error: any) {
    console.error('加载供应商列表失败:', error)
  }
}

// 加载待付款账单
const loadBills = async () => {
  try {
    loading.value = true
    const vendorId = selectedVendor.value ? Number(selectedVendor.value) : undefined
    const status = filterStatus.value || undefined
    
    console.log('=== 前端加载账单 ===')
    console.log('选中供应商ID:', vendorId)
    console.log('筛选状态:', status)
    
    const bills = await getPendingBills(vendorId, status)
    
    console.log('返回账单数量:', bills?.length || 0)
    if (bills && bills.length > 0) {
      bills.forEach((bill: any, idx: number) => {
        console.log(`  账单${idx + 1}: ${bill.billNo}, 供应商: ${bill.vendorName}, 状态: ${bill.status}, 待付: ${bill.unpaidAmount}`)
      })
    }
    console.log('==================\n')
    
    pendingBills.value = bills || []
    
    // 如果当前选中的账单不在列表中，清除选择
    if (selectedBill.value && !bills.find(b => b.id === selectedBill.value!.id)) {
      selectedBill.value = null
    }
  } catch (error: any) {
    console.error('加载账单列表失败:', error)
    ElMessage.error('加载账单列表失败: ' + (error.message || ''))
  } finally {
    loading.value = false
  }
}

// 选择账单
const handleSelectBill = (bill: Bill) => {
  selectedBill.value = bill
  // 默认付款金额为全部待付金额
  paymentForm.value.amount = Number(bill.unpaidAmount) || 0
}

// 确认付款
const handleConfirmPayment = async () => {
  if (!selectedBill.value) {
    ElMessage.warning('请先选择一个账单')
    return
  }
  
  if (paymentForm.value.amount <= 0) {
    ElMessage.warning('请输入付款金额')
    return
  }
  
  if (paymentForm.value.amount > selectedBill.value.unpaidAmount) {
    ElMessage.warning('付款金额不能超过待付款金额')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确认支付 ¥${paymentForm.value.amount.toFixed(2)} 给 ${selectedBill.value.vendorName}？`,
      '确认付款',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    submitting.value = true
    
    await createPayment({
      invoiceId: Number(selectedBill.value.id),
      amount: paymentForm.value.amount,
      paymentDate: paymentForm.value.paymentDate,
      paymentMethod: paymentForm.value.paymentMethod
    })
    
    ElMessage.success('付款成功')
    
    // 重新加载账单列表
    await loadBills()
    selectedBill.value = null
    
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('付款失败:', error)
      ElMessage.error(error.message || '付款失败')
    }
  } finally {
    submitting.value = false
  }
}

// 查看账单详情
const handleView = () => {
  if (!selectedBill.value) {
    ElMessage.warning('请先选择一个账单')
    return
  }
  router.push(`/ap/bills/${selectedBill.value.id}`)
}

// 格式化数字
const formatNumber = (num: number | null | undefined) => {
  if (!num) return '0.00'
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 获取状态标签类型
const getStatusTagType = (status: string) => {
  const typeMap: Record<string, any> = {
    pending: '',
    partial: 'warning',
    paid: 'success',
    overdue: 'danger',
    draft: 'info'
  }
  return typeMap[status] || ''
}

// 获取状态文字
const getStatusLabel = (status: string) => {
  const labelMap: Record<string, string> = {
    pending: '待付款',
    partial: '部分付款',
    paid: '已付款',
    overdue: '已逾期',
    draft: '草稿'
  }
  return labelMap[status] || status
}

onMounted(() => {
  loadVendors()
  loadBills()
})
</script>

<style lang="scss" scoped>
.payments-page {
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
  
  .content-layout {
    display: flex;
    gap: 24px;
    margin-top: 20px;
  }
  
  .left-panel {
    flex: 0 0 350px;
    
    .filter-section {
      margin-bottom: 24px;
      
      h4 {
        margin: 0 0 12px;
        font-size: 14px;
        font-weight: 600;
        color: #303133;
      }
      
      .el-radio {
        display: block;
        margin-bottom: 8px;
        margin-right: 0;
      }
    }
    
    .bills-section {
      h4 {
        margin: 0 0 8px;
        font-size: 14px;
        font-weight: 600;
        color: #303133;
      }
      
      .pending-count {
        margin-bottom: 12px;
        font-size: 12px;
        color: #909399;
      }
      
      .bill-list {
        .bill-item {
          padding: 12px;
          margin-bottom: 8px;
          background: #f5f7fa;
          border-radius: 4px;
          cursor: pointer;
          transition: all 0.2s;
          
          &:hover {
            background: #ecf5ff;
          }
          
          &.selected {
            background: #ecf5ff;
            border: 1px solid #409eff;
          }
          
          .bill-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 8px;
            
            .bill-no {
              font-weight: 600;
              color: #303133;
            }
          }
          
          .bill-vendor {
            font-size: 12px;
            color: #606266;
            margin-bottom: 8px;
          }
          
          .bill-footer {
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-size: 12px;
            
            .due-date {
              color: #909399;
            }
            
            .amount {
              font-weight: 600;
              color: #f56c6c;
            }
          }
        }
      }
    }
  }
  
  .right-panel {
    flex: 1;
    
    .payment-form {
      h4 {
        margin: 0 0 16px;
        font-size: 16px;
        font-weight: 600;
        color: #303133;
      }
      
      .action-buttons {
        margin-top: 24px;
        display: flex;
        gap: 12px;
        justify-content: flex-end;
      }
    }
  }
}
</style>


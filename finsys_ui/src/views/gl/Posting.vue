<template>
  <div class="posting-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>过账中心</h3>
            <p class="subtitle">审核并过账待处理的账单和发票</p>
          </div>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 账单过账 -->
        <el-tab-pane label="采购账单" name="bills">
          <div class="filter-bar">
            <el-radio-group v-model="billStatusFilter" @change="loadBills">
              <el-radio value="">全部</el-radio>
              <el-radio value="draft">草稿</el-radio>
              <el-radio value="pending">待付款</el-radio>
            </el-radio-group>
            <el-button icon="Refresh" @click="loadBills" style="margin-left: 12px;">刷新</el-button>
          </div>
          
          <el-table 
            v-loading="loadingBills" 
            :data="bills" 
            style="width: 100%; margin-top: 16px;"
          >
            <el-table-column label="账单编号" width="180" prop="billNo" />
            <el-table-column label="供应商" min-width="150" prop="vendorName" />
            <el-table-column label="到期日期" width="120" prop="dueDate" />
            <el-table-column label="总金额" width="120" align="right">
              <template #default="{ row }">
                ¥{{ formatNumber(row.totalAmount) }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)" size="small">
                  {{ getStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button 
                  v-if="row.status === 'draft'" 
                  type="success" 
                  size="small"
                  @click="handlePostBill(row)"
                >
                  过账
                </el-button>
                <el-button 
                  v-if="row.status === 'pending'" 
                  type="warning" 
                  size="small"
                  @click="handleCancelBill(row)"
                >
                  取消过账
                </el-button>
                <el-tag v-if="row.status === 'paid'" type="success" size="small">已完成</el-tag>
              </template>
            </el-table-column>
          </el-table>
          
          <el-empty v-if="!loadingBills && bills.length === 0" description="暂无账单数据" />
        </el-tab-pane>
        
        <!-- 发票过账 -->
        <el-tab-pane label="销售发票" name="invoices">
          <div class="filter-bar">
            <el-radio-group v-model="invoiceStatusFilter" @change="loadInvoices">
              <el-radio value="">全部</el-radio>
              <el-radio value="draft">草稿</el-radio>
              <el-radio value="pending">待收款</el-radio>
            </el-radio-group>
            <el-button icon="Refresh" @click="loadInvoices" style="margin-left: 12px;">刷新</el-button>
          </div>
          
          <el-table 
            v-loading="loadingInvoices" 
            :data="invoices" 
            style="width: 100%; margin-top: 16px;"
          >
            <el-table-column label="发票编号" width="180" prop="invoiceNo">
              <template #default="{ row }">
                {{ row.invoiceNo || row.billNo }}
              </template>
            </el-table-column>
            <el-table-column label="客户" min-width="150" prop="customerName">
              <template #default="{ row }">
                {{ row.customerName || row.vendorName }}
              </template>
            </el-table-column>
            <el-table-column label="到期日期" width="120" prop="dueDate" />
            <el-table-column label="总金额" width="120" align="right">
              <template #default="{ row }">
                ¥{{ formatNumber(row.totalAmount) }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)" size="small">
                  {{ getStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button 
                  v-if="row.status === 'draft'" 
                  type="success" 
                  size="small"
                  @click="handlePostInvoice(row)"
                >
                  过账
                </el-button>
                <el-button 
                  v-if="row.status === 'pending'" 
                  type="warning" 
                  size="small"
                  @click="handleCancelInvoice(row)"
                >
                  取消过账
                </el-button>
                <el-tag v-if="row.status === 'paid'" type="success" size="small">已完成</el-tag>
              </template>
            </el-table-column>
          </el-table>
          
          <el-empty v-if="!loadingInvoices && invoices.length === 0" description="暂无发票数据" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBillList } from '@/api/ap/bills'
import { getInvoiceList } from '@/api/ar/invoices'
import request from '@/utils/request'
import type { Bill, Invoice } from '@/types'

const activeTab = ref('bills')
const loadingBills = ref(false)
const loadingInvoices = ref(false)
const bills = ref<Bill[]>([])
const invoices = ref<Invoice[]>([])
const billStatusFilter = ref('')
const invoiceStatusFilter = ref('')

// 加载账单列表
const loadBills = async () => {
  try {
    loadingBills.value = true
    const result = await getBillList({ 
      pageSize: 1000,
      status: billStatusFilter.value || undefined
    })
    bills.value = result.list || []
  } catch (error: any) {
    console.error('加载账单列表失败:', error)
    ElMessage.error('加载账单列表失败')
  } finally {
    loadingBills.value = false
  }
}

// 加载发票列表
const loadInvoices = async () => {
  try {
    loadingInvoices.value = true
    const result = await getInvoiceList({ 
      pageSize: 1000,
      status: invoiceStatusFilter.value || undefined
    })
    invoices.value = result.list || []
  } catch (error: any) {
    console.error('加载发票列表失败:', error)
    ElMessage.error('加载发票列表失败')
  } finally {
    loadingInvoices.value = false
  }
}

// 过账账单
const handlePostBill = async (row: Bill) => {
  try {
    await ElMessageBox.confirm(
      `确认将账单 ${row.billNo} 提交过账吗？`,
      '确认过账',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await request.post(`/ap/bills/${row.id}/submit`)
    ElMessage.success('过账成功')
    await loadBills()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('过账失败:', error)
      ElMessage.error(error.message || '过账失败')
    }
  }
}

// 取消账单过账
const handleCancelBill = async (row: Bill) => {
  try {
    await ElMessageBox.confirm(
      `确认取消账单 ${row.billNo} 的过账吗？`,
      '确认取消',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await request.post(`/ap/bills/${row.id}/cancel`)
    ElMessage.success('已取消过账')
    await loadBills()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('取消失败:', error)
      ElMessage.error(error.message || '取消失败')
    }
  }
}

// 过账发票
const handlePostInvoice = async (row: Invoice) => {
  try {
    await ElMessageBox.confirm(
      `确认将发票 ${row.invoiceNo || row.billNo} 提交过账吗？`,
      '确认过账',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await request.post(`/ar/invoices/${row.id}/submit`)
    ElMessage.success('过账成功')
    await loadInvoices()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('过账失败:', error)
      ElMessage.error(error.message || '过账失败')
    }
  }
}

// 取消发票过账
const handleCancelInvoice = async (row: Invoice) => {
  try {
    await ElMessageBox.confirm(
      `确认取消发票 ${row.invoiceNo || row.billNo} 的过账吗？`,
      '确认取消',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await request.post(`/ar/invoices/${row.id}/cancel`)
    ElMessage.success('已取消过账')
    await loadInvoices()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('取消失败:', error)
      ElMessage.error(error.message || '取消失败')
    }
  }
}

// 标签页切换
const handleTabChange = (tabName: string) => {
  if (tabName === 'bills') {
    loadBills()
  } else if (tabName === 'invoices') {
    loadInvoices()
  }
}

// 格式化数字
const formatNumber = (num: number | null | undefined) => {
  if (!num) return '0.00'
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 获取状态标签类型
const getStatusTagType = (status: string) => {
  const typeMap: Record<string, any> = {
    draft: 'info',
    pending: 'warning',
    partial: '',
    paid: 'success',
    overdue: 'danger'
  }
  return typeMap[status] || ''
}

// 获取状态文字
const getStatusLabel = (status: string) => {
  const labelMap: Record<string, string> = {
    draft: '草稿',
    pending: '待付款/待收款',
    partial: '部分付款',
    paid: '已完成',
    overdue: '已逾期'
  }
  return labelMap[status] || status
}

onMounted(() => {
  loadBills()
})
</script>

<style lang="scss" scoped>
.posting-page {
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
  
  .filter-bar {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 16px;
  }
}
</style>

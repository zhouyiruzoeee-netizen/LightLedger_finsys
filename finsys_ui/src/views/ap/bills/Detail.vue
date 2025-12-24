<template>
  <div class="bill-detail-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>账单详情</h3>
            <p class="subtitle">账单编号: {{ bill.billNo }}</p>
          </div>
          <div class="actions">
            <el-button @click="handleBack">返回</el-button>
            <el-button type="primary" @click="handleEdit">编辑</el-button>
            <el-button type="success" @click="handlePayment">记录付款</el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="供应商">
          {{ bill.vendorName }}
        </el-descriptions-item>
        <el-descriptions-item label="账单日期">
          {{ bill.billDate }}
        </el-descriptions-item>
        <el-descriptions-item label="到期日期">
          {{ bill.dueDate }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(bill.status)">
            {{ getStatusLabel(bill.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总金额">
          <span class="amount">¥{{ formatNumber(bill.totalAmount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="已付金额">
          <span class="amount">¥{{ formatNumber(bill.paidAmount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="待付款">
          <span class="amount unpaid">¥{{ formatNumber(bill.unpaidAmount) }}</span>
        </el-descriptions-item>
      </el-descriptions>

      <!-- 明细行 -->
      <el-divider content-position="left">账单明细</el-divider>
      
      <el-table :data="bill.items" style="width: 100%">
        <el-table-column label="描述" prop="description" />
        <el-table-column label="数量" width="100" prop="quantity" />
        <el-table-column label="单价" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.price) }}
          </template>
        </el-table-column>
        <el-table-column label="税率%" width="100" prop="taxRate" />
        <el-table-column label="费用科目" width="150" prop="accountCode" />
        <el-table-column label="金额" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.quantity * row.price) }}
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 付款记录 -->
      <el-divider content-position="left">付款记录</el-divider>
      
      <el-table :data="bill.payments" style="width: 100%">
        <el-table-column label="付款日期" prop="paymentDate" />
        <el-table-column label="付款方式" prop="paymentMethod" />
        <el-table-column label="付款金额" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.amount) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'completed' ? 'success' : 'warning'">
              {{ row.status === 'completed' ? '已完成' : '处理中' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

// 模拟账单数据
const bill = ref({
  id: route.params.id,
  billNo: 'BILL-20230601-001',
  vendorName: 'ABC供应商有限公司',
  billDate: '2023-06-01',
  dueDate: '2023-06-30',
  status: 'pending',
  totalAmount: 11300,
  paidAmount: 0,
  unpaidAmount: 11300,
  items: [
    {
      description: '办公设备采购',
      quantity: 10,
      price: 1000,
      taxRate: 13,
      accountCode: '5001'
    }
  ],
  payments: []
})

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2 })
}

const getStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    draft: '草稿',
    pending: '待付款',
    partial: '部分付款',
    paid: '已付款',
    overdue: '逾期'
  }
  return labels[status] || status
}

const getStatusTagType = (status: string) => {
  const types: Record<string, any> = {
    draft: 'info',
    pending: 'warning',
    partial: '',
    paid: 'success',
    overdue: 'danger'
  }
  return types[status] || ''
}

const handleBack = () => {
  router.back()
}

const handleEdit = () => {
  router.push(`/ap/bills/${route.params.id}/edit`)
}

const handlePayment = () => {
  ElMessage.info('记录付款功能开发中')
}
</script>

<style lang="scss" scoped>
.bill-detail-page {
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
  
  .amount {
    font-weight: bold;
    font-size: 16px;
    
    &.unpaid {
      color: #f56c6c;
    }
  }
}
</style>
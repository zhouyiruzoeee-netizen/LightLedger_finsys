<template>
  <div class="claim-detail-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>报销单详情</h3>
            <p class="subtitle">报销单编号: {{ claim.claimNo }}</p>
          </div>
          <div class="actions">
            <el-button @click="handleBack">返回</el-button>
            <el-button type="primary" @click="handleEdit">编辑</el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="员工编号">
          {{ claim.employeeId }}
        </el-descriptions-item>
        <el-descriptions-item label="日期">
          {{ claim.date }}
        </el-descriptions-item>
        <el-descriptions-item label="费用类型">
          {{ getExpenseTypeLabel(claim.expenseType) }}
        </el-descriptions-item>
        <el-descriptions-item label="金额">
          <span class="amount">¥{{ formatNumber(claim.amount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(claim.status)">
            {{ getStatusLabel(claim.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="说明" :span="2">
          {{ claim.description }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

// 模拟报销单数据
const claim = ref({
  id: route.params.id,
  claimNo: 'CLM20230601001',
  employeeId: 'EMP001',
  date: '2023-06-01',
  expenseType: 'travel',
  amount: 1200.00,
  status: 'pending',
  description: '出差至上海参加会议产生的差旅费用'
})

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2 })
}

const getExpenseTypeLabel = (type: string) => {
  const labels: Record<string, string> = {
    travel: '差旅费',
    meal: '餐费',
    transportation: '交通费',
    office_supply: '办公用品',
    communication: '通讯费',
    training: '培训费',
    other: '其他'
  }
  return labels[type] || type
}

const getStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    draft: '草稿',
    pending: '待审批',
    approved: '已批准',
    rejected: '已驳回'
  }
  return labels[status] || status
}

const getStatusTagType = (status: string) => {
  const types: Record<string, any> = {
    draft: 'info',
    pending: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return types[status] || ''
}

const handleBack = () => {
  router.back()
}

const handleEdit = () => {
  router.push(`/expense/claims/${route.params.id}/edit`)
}
</script>

<style lang="scss" scoped>
.claim-detail-page {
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
    color: #f56c6c;
  }
}
</style>
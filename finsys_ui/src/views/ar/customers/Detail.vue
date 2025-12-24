<template>
  <div class="customer-detail-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>客户详情</h3>
            <p class="subtitle">客户编号: {{ customer.code }}</p>
          </div>
          <div class="actions">
            <el-button @click="handleBack">返回</el-button>
            <el-button type="primary" @click="handleEdit">编辑</el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="客户名称" min-width="150">
          {{ customer.name }}
        </el-descriptions-item>
        <el-descriptions-item label="状态" min-width="150">
          <el-tag :type="customer.status === 'active' ? 'success' : 'info'">
            {{ customer.status === 'active' ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="联系人" min-width="150">
          {{ customer.contactPerson }}
        </el-descriptions-item>
        <el-descriptions-item label="联系电话" min-width="150">
          {{ customer.contactPhone }}
        </el-descriptions-item>
        <el-descriptions-item label="电子邮箱" min-width="150">
          {{ customer.contactEmail }}
        </el-descriptions-item>
        <el-descriptions-item label="付款条款" min-width="150">
          {{ customer.paymentTerms }}
        </el-descriptions-item>
        <el-descriptions-item label="地址" min-width="150">
          {{ customer.address }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" min-width="150">
          {{ customer.remark }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 相关发票 -->
      <el-divider content-position="left">相关发票</el-divider>
      
      <el-table :data="invoices" style="width: 100%">
        <el-table-column label="发票编号" width="150">
          <template #default="{ row }">
            <el-link type="primary">{{ row.invoiceNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column label="开票日期" width="120" prop="invoiceDate" />
        <el-table-column label="到期日期" width="120" prop="dueDate" />
        <el-table-column label="总金额" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.totalAmount) }}
          </template>
        </el-table-column>
        <el-table-column label="已收" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.paidAmount) }}
          </template>
        </el-table-column>
        <el-table-column label="待收款" width="120" align="right">
          <template #default="{ row }">
            <span class="text-success">¥{{ formatNumber(row.unpaidAmount) }}</span>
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
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

// 模拟客户数据
const customer = ref({
  id: route.params.id,
  code: 'CUS2023001',
  name: 'ABC客户有限公司',
  contactPerson: '李经理',
  contactPhone: '13800138000',
  contactEmail: 'li@abc.com',
  address: '北京市朝阳区某某路456号',
  paymentTerms: '月结30天',
  remark: '长期合作伙伴',
  status: 'active'
})

// 模拟发票数据
const invoices = ref([
  {
    id: '1',
    invoiceNo: 'INV-20230601-001',
    invoiceDate: '2023-06-01',
    dueDate: '2023-06-30',
    totalAmount: 11300,
    paidAmount: 0,
    unpaidAmount: 11300,
    status: 'pending'
  },
  {
    id: '2',
    invoiceNo: 'INV-20230615-002',
    invoiceDate: '2023-06-15',
    dueDate: '2023-07-15',
    totalAmount: 22600,
    paidAmount: 10000,
    unpaidAmount: 12600,
    status: 'partial'
  }
])

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2 })
}

const getStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    draft: '草稿',
    pending: '待收款',
    partial: '部分收款',
    paid: '已收款',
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
  router.push(`/ar/customers/${route.params.id}/edit`)
}
</script>

<style lang="scss" scoped>
.customer-detail-page {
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
}
</style>
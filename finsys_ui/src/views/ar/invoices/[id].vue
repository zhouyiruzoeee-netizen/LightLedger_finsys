<template>
  <div class="invoice-detail-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>发票详情</h3>
            <p class="subtitle">查看发票详细信息</p>
          </div>
          <div class="header-actions">
            <el-button @click="handleBack">返回</el-button>
            <el-button v-if="invoice.status === 'draft' || invoice.status === 'pending'" type="primary" @click="handleEdit">编辑</el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="发票号">
          {{ invoice.billNo || invoice.invoiceNo }}
        </el-descriptions-item>
        <el-descriptions-item label="客户">
          {{ invoice.vendorName || invoice.customerName }}
        </el-descriptions-item>
        <el-descriptions-item label="开票日期">
          {{ formatDate(invoice.createdAt) }}
        </el-descriptions-item>
        <el-descriptions-item label="到期日期">
          {{ invoice.dueDate }}
        </el-descriptions-item>
        <el-descriptions-item label="总金额">
          ¥{{ formatNumber(invoice.totalAmount || invoice.amount || 0) }}
        </el-descriptions-item>
        <el-descriptions-item label="已收金额">
          ¥{{ formatNumber(invoice.paidAmount || invoice.received || 0) }}
        </el-descriptions-item>
        <el-descriptions-item label="未收金额">
          ¥{{ formatNumber(invoice.unpaidAmount || invoice.unpaid || 0) }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(invoice.status)">
            {{ getStatusLabel(invoice.status) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <div class="section-title">发票项目</div>
      <el-table :data="invoice.lineItems || []" border style="width: 100%; margin-top: 16px;">
        <el-table-column label="项目描述" prop="description" />
        <el-table-column label="数量" width="100" prop="quantity" />
        <el-table-column label="单价" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.unitPrice) }}
          </template>
        </el-table-column>
        <el-table-column label="收入科目" width="200">
          <template #default="{ row }">
            {{ row.accountCode || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="金额" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.amount) }}
          </template>
        </el-table-column>
      </el-table>

      <div class="section-title" style="margin-top: 24px;">收款记录</div>
      <el-table :data="receipts" border style="width: 100%; margin-top: 16px;">
        <el-table-column label="收款日期" width="150" prop="date" />
        <el-table-column label="收款方式" width="120" prop="method" />
        <el-table-column label="收款金额" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.amount) }}
          </template>
        </el-table-column>
        <el-table-column label="备注" prop="remark" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getInvoiceById } from '@/api/ar/invoices'
import type { Invoice } from '@/types'

const route = useRoute()
const router = useRouter()
const invoice = ref<Invoice>({
  id: '',
  status: 'draft'
})
const receipts = ref([])

// 格式化数字
const formatNumber = (num: number = 0) => {
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2 })
}

// 格式化日期
const formatDate = (date: string | undefined) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}

// 获取状态标签文本
const getStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    draft: '草稿',
    pending: '待处理',
    partial: '部分收款',
    paid: '已收款',
    overdue: '逾期'
  }
  return labels[status] || status
}

// 获取状态标签类型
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

// 加载发票详情
const loadInvoice = async () => {
  try {
    const id = route.params.id
    const data = await getInvoiceById(id)
    invoice.value = data
  } catch (error) {
    ElMessage.error('加载发票详情失败')
    console.error('加载发票详情失败:', error)
  }
}

onMounted(() => {
  loadInvoice()
})

// 返回上一页
const handleBack = () => {
  router.back()
}

// 编辑发票
const handleEdit = () => {
  router.push(`/ar/invoices/${route.params.id}/edit`)
}
</script>

<style lang="scss" scoped>
.invoice-detail-page {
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
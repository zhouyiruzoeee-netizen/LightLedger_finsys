<template>
  <div class="invoices-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>发票管理</h3>
            <p class="subtitle">管理销售发票和收款信息</p>
          </div>
          <el-button type="primary" icon="Plus" @click="handleAdd">
            新建发票
          </el-button>
        </div>
      </template>
      
      <div class="filter-bar" style="margin-bottom: 16px;">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索发票号、客户..."
          prefix-icon="Search"
          style="width: 300px"
          clearable
          @clear="loadInvoices"
        />
        
        <el-select 
          v-model="filterStatus" 
          placeholder="全部状态" 
          style="width: 150px; margin-left: 12px;"
          clearable
          @change="loadInvoices"
        >
          <el-option label="全部状态" value="" />
          <el-option label="草稿" value="draft" />
          <el-option label="待收款" value="pending" />
          <el-option label="部分收款" value="partial" />
          <el-option label="已收款" value="paid" />
          <el-option label="逾期" value="overdue" />
        </el-select>
        
        <el-button icon="Refresh" @click="loadInvoices" style="margin-left: 12px;">刷新</el-button>
      </div>
      
      <el-table v-loading="loading" :data="invoiceList" style="width: 100%">
        <el-table-column label="发票号" width="150" prop="billNo">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.billNo || row.invoiceNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column label="客户" min-width="180" prop="vendorName" />
        <el-table-column label="开票日期" width="120" prop="createdAt">
          <template #default="{ row }">
            {{ row.createdAt ? new Date(row.createdAt).toLocaleDateString('zh-CN') : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="到期日期" width="120" prop="dueDate" />
        <el-table-column label="金额" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.totalAmount || row.amount || 0) }}
          </template>
        </el-table-column>
        <el-table-column label="已收金额" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.paidAmount || row.received || 0) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link icon="View" @click="handleView(row)" size="small">查看</el-button>
            <el-button link icon="Edit" @click="handleEdit(row)" size="small">编辑</el-button>
            <el-button 
              v-if="row.status === 'draft'" 
              link 
              type="success" 
              @click="handleSubmit(row)"
              size="small"
            >
              提交过账
            </el-button>
            <el-button 
              v-if="row.status === 'pending'" 
              link 
              type="warning" 
              @click="handleCancel(row)"
              size="small"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="!loading && invoiceList.length === 0" description="暂无发票数据" />
      
      <el-pagination
        v-if="total > 0"
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 16px; justify-content: flex-end"
        @size-change="loadInvoices"
        @current-change="loadInvoices"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { Invoice } from '@/types'
import { getInvoiceList } from '@/api/ar/invoices'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const invoiceList = ref<Invoice[]>([])
const searchKeyword = ref('')
const filterStatus = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadInvoices = async () => {
  try {
    loading.value = true
    const result = await getInvoiceList({
      keyword: searchKeyword.value || undefined,
      status: filterStatus.value || undefined,
      page: page.value,
      pageSize: pageSize.value
    })
    invoiceList.value = result.list || []
    total.value = result.total || 0
  } catch (error: any) {
    ElMessage.error('加载发票列表失败')
    console.error('加载发票列表失败:', error)
    invoiceList.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadInvoices()
})

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN')
}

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

const handleAdd = () => {
  router.push('/ar/invoices/new')
}

const handleView = (invoice: Invoice) => {
  router.push(`/ar/invoices/${invoice.id}`)
}

const handleEdit = (invoice: Invoice) => {
  // 草稿状态或确认状态（pending）可以编辑
  if (invoice.status !== 'draft' && invoice.status !== 'pending') {
    ElMessage.warning('只有草稿状态或待处理状态的发票可以编辑')
    return
  }
  router.push(`/ar/invoices/${invoice.id}/edit`)
}

// 提交过账
const handleSubmit = async (row: Invoice) => {
  try {
    await ElMessageBox.confirm(
      `确认将发票 ${row.billNo || row.invoiceNo} 提交过账吗？提交后状态将变为"待收款"`,
      '确认提交',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await request.post(`/ar/invoices/${row.id}/submit`)
    ElMessage.success('提交成功')
    await loadInvoices()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('提交失败:', error)
      ElMessage.error(error.message || '提交失败')
    }
  }
}

// 取消发票
const handleCancel = async (row: Invoice) => {
  try {
    await ElMessageBox.confirm(
      `确认取消发票 ${row.billNo || row.invoiceNo} 吗？取消后状态将变回"草稿"`,
      '确认取消',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await request.post(`/ar/invoices/${row.id}/cancel`)
    ElMessage.success('已取消')
    await loadInvoices()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('取消失败:', error)
      ElMessage.error(error.message || '取消失败')
    }
  }
}
</script>

<style lang="scss" scoped>
.invoices-page {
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
}
</style>
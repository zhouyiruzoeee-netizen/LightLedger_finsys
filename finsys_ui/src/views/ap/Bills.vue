<template>
  <div class="bills-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>账单管理</h3>
            <p class="subtitle">管理采购账单和付款信息</p>
          </div>
          <el-button type="primary" icon="Plus" @click="handleAdd">
            新建账单
          </el-button>
        </div>
      </template>
      
      <div class="filter-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索账单号、供应商..."
          prefix-icon="Search"
          style="width: 300px"
          clearable
          @clear="loadBills"
        />
        
        <el-select 
          v-model="filterStatus" 
          placeholder="全部状态" 
          style="width: 150px"
          clearable
          @change="loadBills"
        >
          <el-option label="全部状态" value="" />
          <el-option label="草稿" value="draft" />
          <el-option label="待付款" value="pending" />
          <el-option label="部分付款" value="partial" />
          <el-option label="已付款" value="paid" />
          <el-option label="逾期" value="overdue" />
        </el-select>
        
        <el-button icon="Refresh" @click="loadBills">刷新</el-button>
      </div>
      
      <el-table v-loading="loading" :data="bills" style="width: 100%">
        <template #empty>
          <el-empty description="暂无账单数据" />
        </template>
        <el-table-column label="账单号" width="150">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.billNo }}</el-link>
          </template>
        </el-table-column>
        
        <el-table-column label="供应商" min-width="180" prop="vendorName" />
        
        <el-table-column label="到期日期" width="120" prop="dueDate" />
        
        <el-table-column label="总金额" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.totalAmount) }}
          </template>
        </el-table-column>
        
        <el-table-column label="已付" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.paidAmount) }}
          </template>
        </el-table-column>
        
        <el-table-column label="待付款" width="120" align="right">
          <template #default="{ row }">
            <span class="text-danger">¥{{ formatNumber(row.unpaidAmount) }}</span>
          </template>
        </el-table-column>
        
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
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
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { Bill } from '@/types'
import { getBillList } from '@/api/ap/bills'
import request from '@/utils/request'

const router = useRouter()
const searchKeyword = ref('')
const filterStatus = ref('')
const loading = ref(false)
const bills = ref<Bill[]>([])

const loadBills = async () => {
  try {
    loading.value = true
    const result = await getBillList({
      keyword: searchKeyword.value || undefined,
      status: filterStatus.value || undefined,
      page: 1,
      pageSize: 100
    })
    bills.value = result?.list || []
  } catch (error: any) {
    ElMessage.error('加载账单列表失败')
    console.error('加载账单列表失败:', error)
    bills.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadBills()
})

// 移除 watch，改用 @change 事件触发

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN')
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

const handleAdd = () => {
  router.push('/ap/bills/new')
}

const handleView = (row: Bill) => {
  router.push(`/ap/bills/${row.id}`)
}

const handleEdit = (row: Bill) => {
  router.push(`/ap/bills/${row.id}/edit`)
}

// 提交过账
const handleSubmit = async (row: Bill) => {
  try {
    await ElMessageBox.confirm(
      `确认将账单 ${row.billNo} 提交过账吗？提交后状态将变为"待付款"`,
      '确认提交',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await request.post(`/ap/bills/${row.id}/submit`)
    ElMessage.success('提交成功')
    await loadBills()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('提交失败:', error)
      ElMessage.error(error.message || '提交失败')
    }
  }
}

// 取消账单
const handleCancel = async (row: Bill) => {
  try {
    await ElMessageBox.confirm(
      `确认取消账单 ${row.billNo} 吗？取消后状态将变回"草稿"`,
      '确认取消',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await request.post(`/ap/bills/${row.id}/cancel`)
    ElMessage.success('已取消')
    await loadBills()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('取消失败:', error)
      ElMessage.error(error.message || '取消失败')
    }
  }
}
</script>

<style lang="scss" scoped>
.bills-page {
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
    gap: 12px;
    margin-bottom: 20px;
  }
}
</style>
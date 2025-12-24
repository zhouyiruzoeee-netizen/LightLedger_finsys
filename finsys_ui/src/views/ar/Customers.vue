<template>
  <div class="customers-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>客户管理</h3>
            <p class="subtitle">管理客户信息和应收账款</p>
          </div>
          <el-button type="primary" icon="Plus" @click="handleAdd">
            新增客户
          </el-button>
        </div>
      </template>
      
      <div class="filter-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索客户名称、编号、联系人..."
          prefix-icon="Search"
          style="width: 400px"
        />
        
        <el-select v-model="filterStatus" placeholder="全部状态" style="width: 150px">
          <el-option label="全部状态" value="" />
          <el-option label="启用" value="active" />
          <el-option label="禁用" value="inactive" />
        </el-select>
      </div>
      
      <div class="summary-bar">
        <div class="summary-item">
          <span class="label">总客户数</span>
          <span class="value">5 家</span>
        </div>
        <div class="summary-item">
          <span class="label">启用中</span>
          <span class="value success">4 家</span>
        </div>
        <div class="summary-item">
          <span class="label">应收余额合计</span>
          <span class="value success">¥449,900</span>
        </div>
      </div>
      
      <el-table v-loading="loading" :data="customers" style="width: 100%">
        <template #empty>
          <el-empty description="暂无客户数据" />
        </template>
        <el-table-column label="客户编号" width="120" prop="code" />
        
        <el-table-column label="客户名称" min-width="200">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.name }}</el-link>
          </template>
        </el-table-column>
        
        <el-table-column label="联系人" width="120" prop="contactPerson" />
        
        <el-table-column label="联系方式" width="180">
          <template #default="{ row }">
            <div style="font-size: 13px">
              <div>{{ row.contactPhone }}</div>
              <div style="color: #909399">{{ row.contactEmail }}</div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="付款条款" width="120" prop="paymentTerms" />
        
        <el-table-column label="应收余额状态" width="140" align="right">
          <template #default="{ row }">
            <span class="text-success">¥{{ formatNumber(row.unpaidAmount) }}</span>
            <el-tag
              :type="row.status === 'active' ? 'success' : 'info'"
              size="small"
              style="margin-left: 8px"
            >
              {{ row.status === 'active' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(row)">删除</el-button>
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
import type { Customer } from '@/types'
import { getCustomerList, deleteCustomer } from '@/api/ar/customers'

const router = useRouter()
const searchKeyword = ref('')
const filterStatus = ref('')
const loading = ref(false)
const customers = ref<Customer[]>([])

const loadCustomers = async () => {
  try {
    loading.value = true
    const result = await getCustomerList({
      keyword: searchKeyword.value || undefined,
      status: filterStatus.value || undefined,
      page: 1,
      pageSize: 100
    })
    customers.value = result?.list || []
  } catch (error: any) {
    ElMessage.error('加载客户列表失败')
    console.error('加载客户列表失败:', error)
    customers.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCustomers()
})

watch([searchKeyword, filterStatus], () => {
  loadCustomers()
})

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN')
}

const handleAdd = () => {
  router.push('/ar/customers/new')
}

const handleEdit = (row: Customer) => {
  router.push(`/ar/customers/${row.id}/edit`)
}

const handleView = (row: Customer) => {
  router.push(`/ar/customers/${row.id}`)
}

const handleDelete = async (row: Customer) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除客户"${row.name}"吗？删除后不可恢复。`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    await deleteCustomer(row.id)
    ElMessage.success('删除客户成功')
    await loadCustomers()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除客户失败')
      console.error('删除客户失败:', error)
    }
  }
}

const handleMore = (row: Customer) => {
  ElMessage.info('更多操作')
}
</script>

<style lang="scss" scoped>
.customers-page {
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
  
  .summary-bar {
    display: flex;
    gap: 40px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 20px;
    
    .summary-item {
      display: flex;
      flex-direction: column;
      gap: 4px;
      
      .label {
        font-size: 13px;
        color: #909399;
      }
      
      .value {
        font-size: 18px;
        font-weight: 600;
        color: #303133;
        
        &.success {
          color: #67c23a;
        }
      }
    }
  }
}
</style>

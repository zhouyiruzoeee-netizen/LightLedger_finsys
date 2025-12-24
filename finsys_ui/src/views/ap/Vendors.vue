<template>
  <div class="vendors-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>供应商管理</h3>
            <p class="subtitle">管理供应商信息和应付账款</p>
          </div>
          <el-button type="primary" icon="Plus" @click="handleAdd">
            新增供应商
          </el-button>
        </div>
      </template>
      
      <div class="filter-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索供应商名称、编号、联系人..."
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
          <span class="label">总供应商数</span>
          <span class="value">5 家</span>
        </div>
        <div class="summary-item">
          <span class="label">启用中</span>
          <span class="value success">4 家</span>
        </div>
        <div class="summary-item">
          <span class="label">应付余额合计</span>
          <span class="value danger">¥437,100</span>
        </div>
      </div>
      
      <el-table :data="vendors" v-loading="loading" style="width: 100%">
        <el-table-column label="供应商编号" width="120" prop="code" />
        
        <el-table-column label="供应商名称" min-width="200">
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
        
        <el-table-column label="付款方式" width="120" prop="paymentTerms" />
        
        <el-table-column label="应付余额状态" width="140" align="right">
          <template #default="{ row }">
            <span class="text-danger">¥{{ formatNumber(row.unpaidAmount) }}</span>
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
      
      <div class="pagination">
        <el-pagination
          :current-page="1"
          :page-size="10"
          :total="5"
          layout="prev, pager, next"
          background
        />
      </div>
    </el-card>
    
    <!-- Add/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="formData" label-width="100px">
        <el-form-item label="供应商名称" required>
          <el-input v-model="formData.name" placeholder="请输入供应商名称" />
        </el-form-item>
        
        <el-form-item label="供应商编号">
          <el-input v-model="formData.code" placeholder="自动生成" disabled />
        </el-form-item>
        
        <el-form-item label="联系人">
          <el-input v-model="formData.contactPerson" placeholder="请输入联系人" />
        </el-form-item>
        
        <el-form-item label="联系电话">
          <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        
        <el-form-item label="电子邮箱">
          <el-input v-model="formData.contactEmail" placeholder="请输入电子邮箱" />
        </el-form-item>
        
        <el-form-item label="付款方式">
          <el-select v-model="formData.paymentTerms" placeholder="请选择" style="width: 100%">
            <el-option label="月结30天" value="月结30天" />
            <el-option label="月结60天" value="月结60天" />
            <el-option label="季度结算" value="季度结算" />
            <el-option label="货到付款" value="货到付款" />
            <el-option label="预付50%" value="预付50%" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { Vendor } from '@/types'
import { getVendorList, createVendor, updateVendor, deleteVendor } from '@/api/ap/vendors'

const router = useRouter()
const searchKeyword = ref('')
const filterStatus = ref('')
const dialogVisible = ref(false)
const dialogTitle = ref('新增供应商')
const loading = ref(false)

const vendors = ref<Vendor[]>([])

const formData = ref({
  id: '',
  name: '',
  code: '',
  contactPerson: '',
  contactPhone: '',
  contactEmail: '',
  paymentTerms: '',
  status: 'active'
})

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN')
}

const loadVendors = async () => {
  try {
    loading.value = true
    const response = await getVendorList({
      keyword: searchKeyword.value || undefined,
      status: filterStatus.value || undefined,
      page: 1,
      pageSize: 10
    })
    vendors.value = response.list || []
  } catch (error) {
    // 错误已在 request 拦截器中处理
    console.error('加载供应商列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  router.push('/ap/vendors/new')
}

const handleEdit = (row: Vendor) => {
  router.push(`/ap/vendors/${row.id}/edit`)
}

const handleView = (row: Vendor) => {
  router.push(`/ap/vendors/${row.id}`)
}

const handleDelete = async (row: Vendor) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除供应商"${row.name}"吗？删除后不可恢复。`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    await deleteVendor(row.id)
    ElMessage.success('删除供应商成功')
    await loadVendors()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除供应商失败')
      console.error('删除供应商失败:', error)
    }
  }
}

const handleMore = (row: Vendor) => {
  ElMessage.info('更多操作')
}

const handleSubmit = async () => {
  try {
    if (dialogTitle.value === '新增供应商') {
      // 新增供应商 - 调用后端 API
      await createVendor({
        name: formData.value.name,
        code: formData.value.code,
        contactPerson: formData.value.contactPerson,
        contactPhone: formData.value.contactPhone,
        contactEmail: formData.value.contactEmail,
        paymentTerms: formData.value.paymentTerms,
        status: formData.value.status
      })
      // 成功后刷新列表并关闭弹窗
      await loadVendors()
      dialogVisible.value = false
    } else {
      // 编辑供应商
      if (!formData.value.id) {
        ElMessage.error('供应商ID不存在')
        return
      }
      // 调用后端 API 更新
      await updateVendor(formData.value.id, {
        name: formData.value.name,
        code: formData.value.code,
        contactPerson: formData.value.contactPerson,
        contactPhone: formData.value.contactPhone,
        contactEmail: formData.value.contactEmail,
        paymentTerms: formData.value.paymentTerms,
        status: formData.value.status
      })
      // 成功后刷新列表并关闭弹窗
      await loadVendors()
      dialogVisible.value = false
    }
  } catch (error: any) {
    // 错误处理：优先使用后端返回的错误消息
    const errorMessage = error?.response?.data?.message || error?.message || '操作失败，请重试'
    // 如果拦截器已经显示过错误，这里不再重复显示
    if (!error?.response || error.response.status >= 500) {
      ElMessage.error(errorMessage)
    }
    console.error('保存供应商失败:', error)
  }
}

// 页面加载时获取列表
onMounted(() => {
  loadVendors()
})
</script>

<style lang="scss" scoped>
.vendors-page {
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
        
        &.danger {
          color: #f56c6c;
        }
      }
    }
  }
  
  .pagination {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>

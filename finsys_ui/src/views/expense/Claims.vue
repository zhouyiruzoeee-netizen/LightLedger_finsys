<template>
  <div class="claims-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>费用报销</h3>
            <p class="subtitle">提交费用报销申请并查看审批状态</p>
          </div>
          <el-button type="primary" icon="Plus" @click="handleAdd">
            新建报销
          </el-button>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="我的报销" name="my">
          <div class="tab-header">
            <span>待审批</span>
            <span class="count">{{ pendingCount }} 笔</span>
          </div>
          
          <div v-loading="loading" class="claims-list">
            <div
              v-for="claim in myClaims"
              :key="claim.id"
              class="claim-item"
            >
              <div class="claim-header">
                <div class="left">
                  <span class="claim-no">{{ claim.claimNo }}</span>
                  <el-tag :type="getStatusTagType(claim.status)" size="small">
                    {{ getStatusLabel(claim.status) }}
                  </el-tag>
                </div>
                <div class="right">
                  <span class="amount">¥{{ formatNumber(claim.amount) }}</span>
                </div>
              </div>
              
              <div class="claim-body">
                <div class="title">{{ claim.title }}</div>
                <div class="meta">
                  <span>{{ claim.employee }}</span>
                  <span class="divider">·</span>
                  <span>{{ claim.department }}</span>
                  <span class="divider">·</span>
                  <span>{{ claim.date }}</span>
                </div>
              </div>
              
              <div class="claim-footer">
                <el-button link icon="View" @click="handleView(claim)">查看详情</el-button>
                <el-button v-if="claim.status === 'draft'" link icon="Edit">编辑</el-button>
              </div>
            </div>
            <el-empty v-if="!loading && myClaims.length === 0" description="暂无报销记录" />
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="已批准" name="approved">
          <div class="tab-header">
            <span>已批准</span>
            <span class="count">{{ approvedCount }} 笔</span>
          </div>
          
          <el-table v-loading="loading" :data="approvedClaims" style="width: 100%">
            <el-table-column label="报销单号" width="150">
              <template #default="{ row }">
                <el-link type="primary" @click="handleView(row)">{{ row.claimNo }}</el-link>
              </template>
            </el-table-column>
            <el-table-column label="标题" min-width="200" prop="title" />
            <el-table-column label="员工" width="100" prop="employee" />
            <el-table-column label="部门" width="100" prop="department" />
            <el-table-column label="日期" width="120" prop="date" />
            <el-table-column label="金额" width="120" align="right">
              <template #default="{ row }">
                ¥{{ formatNumber(row.amount) }}
              </template>
            </el-table-column>
            <el-table-column label="审批人" width="100" prop="approver" />
            <el-table-column label="审批日期" width="120" prop="approvalDate" />
          </el-table>
          <el-empty v-if="!loading && approvedClaims.length === 0" description="暂无已批准记录" />
        </el-tab-pane>
        
        <el-tab-pane label="已驳回" name="rejected">
          <el-table v-loading="loading" :data="rejectedClaims" style="width: 100%">
            <el-table-column label="报销单号" width="150">
              <template #default="{ row }">
                <el-link type="primary" @click="handleView(row)">{{ row.claimNo }}</el-link>
              </template>
            </el-table-column>
            <el-table-column label="标题" min-width="200" prop="title" />
            <el-table-column label="员工" width="100" prop="employee" />
            <el-table-column label="部门" width="100" prop="department" />
            <el-table-column label="日期" width="120" prop="date" />
            <el-table-column label="金额" width="120" align="right">
              <template #default="{ row }">
                ¥{{ formatNumber(row.amount) }}
              </template>
            </el-table-column>
            <el-table-column label="驳回原因" min-width="200" prop="rejectReason" />
          </el-table>
          <el-empty v-if="!loading && rejectedClaims.length === 0" description="暂无驳回记录" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { ExpenseClaim } from '@/types'
import { getClaimList } from '@/api/expense/claims'

const router = useRouter()
const loading = ref(false)
const activeTab = ref('my')
const allClaims = ref<ExpenseClaim[]>([])

const myClaims = computed(() => {
  return allClaims.value.filter(c => c.status === 'pending' || c.status === 'draft')
})

const approvedClaims = computed(() => {
  return allClaims.value.filter(c => c.status === 'approved')
})

const rejectedClaims = computed(() => {
  return allClaims.value.filter(c => c.status === 'rejected')
})

const pendingCount = computed(() => {
  return myClaims.value.length
})

const approvedCount = computed(() => {
  return approvedClaims.value.length
})

const loadClaims = async (status?: string) => {
  try {
    loading.value = true
    const result = await getClaimList({
      status,
      page: 1,
      pageSize: 100
    })
    allClaims.value = result.list || []
  } catch (error: any) {
    ElMessage.error('加载报销列表失败')
    console.error('加载报销列表失败:', error)
    allClaims.value = []
  } finally {
    loading.value = false
  }
}

const handleTabChange = (tabName: string) => {
  if (tabName === 'my') {
    loadClaims()
  } else if (tabName === 'approved') {
    loadClaims('approved')
  } else if (tabName === 'rejected') {
    loadClaims('rejected')
  }
}

onMounted(() => {
  loadClaims()
})

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN')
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

const handleAdd = () => {
  router.push('/expense/claims/new')
}

const handleView = (claim: ExpenseClaim) => {
  router.push(`/expense/claims/${claim.id}`)
}
</script>

<style lang="scss" scoped>
.claims-page {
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
  
  .tab-header {
    margin-bottom: 16px;
    font-size: 14px;
    color: #606266;
    
    .count {
      margin-left: 8px;
      font-size: 16px;
      font-weight: 600;
      color: #409eff;
    }
  }
  
  .claims-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
    
    .claim-item {
      padding: 16px;
      border: 1px solid #e8e8e8;
      border-radius: 8px;
      transition: all 0.3s;
      
      &:hover {
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      }
      
      .claim-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;
        
        .left {
          display: flex;
          align-items: center;
          gap: 8px;
          
          .claim-no {
            font-weight: 600;
            font-size: 15px;
          }
        }
        
        .right {
          .amount {
            font-size: 18px;
            font-weight: 600;
            color: #f56c6c;
          }
        }
      }
      
      .claim-body {
        margin-bottom: 12px;
        
        .title {
          margin-bottom: 6px;
          font-size: 14px;
          color: #303133;
        }
        
        .meta {
          font-size: 13px;
          color: #909399;
          
          .divider {
            margin: 0 8px;
          }
        }
      }
      
      .claim-footer {
        display: flex;
        gap: 8px;
        padding-top: 12px;
        border-top: 1px solid #f5f7fa;
      }
    }
  }
}
</style>

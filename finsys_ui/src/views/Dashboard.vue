<template>
  <div class="dashboard">
    <div class="page-header">
      <h2>财务概览</h2>
      <p class="subtitle">实时掌握企业财务状况</p>
    </div>
    
    <!-- Stats Cards -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-header">
            <span class="stat-label">本期收入</span>
            <el-icon color="#67c23a"><TrendCharts /></el-icon>
          </div>
          <div class="stat-value">¥{{ formatNumber(stats.revenue) }}</div>
          <div class="stat-footer">
            <el-icon :color="stats.revenueChange >= 0 ? '#67c23a' : '#f56c6c'">
              <component :is="stats.revenueChange >= 0 ? 'Top' : 'Bottom'" />
            </el-icon>
            <span :class="stats.revenueChange >= 0 ? 'text-success' : 'text-danger'">
              {{ stats.revenueChange >= 0 ? '+' : '' }}{{ stats.revenueChange }}%
            </span>
          </div>
        </div>
      </el-col>
      
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-header">
            <span class="stat-label">本期成本</span>
            <el-icon color="#e6a23c"><Histogram /></el-icon>
          </div>
          <div class="stat-value">¥{{ formatNumber(stats.cost) }}</div>
          <div class="stat-footer">
            <el-icon :color="stats.costChange <= 0 ? '#67c23a' : '#f56c6c'">
              <component :is="stats.costChange >= 0 ? 'Top' : 'Bottom'" />
            </el-icon>
            <span :class="stats.costChange <= 0 ? 'text-success' : 'text-danger'">
              {{ stats.costChange >= 0 ? '+' : '' }}{{ stats.costChange }}%
            </span>
          </div>
        </div>
      </el-col>
      
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-header">
            <span class="stat-label">净利润</span>
            <el-icon color="#409eff"><Coin /></el-icon>
          </div>
          <div class="stat-value">¥{{ formatNumber(stats.profit) }}</div>
          <div class="stat-footer">
            <el-icon :color="stats.profitChange >= 0 ? '#67c23a' : '#f56c6c'">
              <component :is="stats.profitChange >= 0 ? 'Top' : 'Bottom'" />
            </el-icon>
            <span :class="stats.profitChange >= 0 ? 'text-success' : 'text-danger'">
              {{ stats.profitChange >= 0 ? '+' : '' }}{{ stats.profitChange }}%
            </span>
          </div>
        </div>
      </el-col>
      
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-header">
            <span class="stat-label">现金余额</span>
            <el-icon color="#909399"><Wallet /></el-icon>
          </div>
          <div class="stat-value">¥{{ formatNumber(stats.cashFlow) }}</div>
          <div class="stat-footer">
            <el-icon :color="stats.cashFlowChange >= 0 ? '#67c23a' : '#f56c6c'">
              <component :is="stats.cashFlowChange >= 0 ? 'Top' : 'Bottom'" />
            </el-icon>
            <span :class="stats.cashFlowChange >= 0 ? 'text-success' : 'text-danger'">
              {{ stats.cashFlowChange >= 0 ? '+' : '' }}{{ stats.cashFlowChange }}%
            </span>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- Quick Stats -->
    <el-row :gutter="20" class="quick-stats">
      <el-col :span="6">
        <el-card class="quick-stat-card">
          <div class="quick-stat-item">
            <div class="quick-stat-icon" style="background: #e3f2fd">
              <el-icon color="#2196f3" :size="24"><Document /></el-icon>
            </div>
            <div class="quick-stat-content">
              <div class="quick-stat-label">应收余额</div>
              <div class="quick-stat-value">¥{{ formatNumber(stats.receivable) }}</div>
              <div class="quick-stat-desc">12笔</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="quick-stat-card">
          <div class="quick-stat-item">
            <div class="quick-stat-icon" style="background: #fff3e0">
              <el-icon color="#ff9800" :size="24"><User /></el-icon>
            </div>
            <div class="quick-stat-content">
              <div class="quick-stat-label">应付余额</div>
              <div class="quick-stat-value">¥{{ formatNumber(stats.payable) }}</div>
              <div class="quick-stat-desc">8笔</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="quick-stat-card">
          <div class="quick-stat-item">
            <div class="quick-stat-icon" style="background: #e8f5e9">
              <el-icon color="#4caf50" :size="24"><CircleCheck /></el-icon>
            </div>
            <div class="quick-stat-content">
              <div class="quick-stat-label">待审批</div>
              <div class="quick-stat-value">{{ stats.pendingItems }}</div>
              <div class="quick-stat-desc">3笔</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="quick-stat-card">
          <div class="quick-stat-item">
            <div class="quick-stat-icon" style="background: #ffebee">
              <el-icon color="#f44336" :size="24"><Warning /></el-icon>
            </div>
            <div class="quick-stat-content">
              <div class="quick-stat-label">待处理事项</div>
              <div class="quick-stat-value">23</div>
              <div class="quick-stat-desc text-danger">需关注</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- Quick Actions -->
    <el-card class="section-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">快捷操作</span>
        </div>
      </template>
      
      <div class="quick-actions">
        <el-button type="primary" icon="Plus" @click="router.push('/gl/journal-entry')">
          新建分录
        </el-button>
        <el-button icon="Document" @click="router.push('/ap/bills')">
          新建账单
        </el-button>
        <el-button icon="Connection" @click="router.push('/gl/reconcile')">
          发起对账
        </el-button>
        <el-button icon="DataAnalysis" @click="router.push('/reports')">
          生成报表
        </el-button>
      </div>
    </el-card>
    
    <!-- Charts and Recent Transactions -->
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="section-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">收入与费用趋势</span>
              <el-link type="primary" @click="router.push('/reports')">查看全部</el-link>
            </div>
          </template>
          
          <div class="chart-container">
            <div v-for="month in monthlyData" :key="month.month" class="chart-bar">
              <div class="chart-bar-label">{{ month.month }}</div>
              <div class="chart-bar-values">
                <div class="chart-bar-item">
                  <div
                    class="chart-bar-fill income"
                    :style="{ width: (month.income / maxMonthlyValue) * 100 + '%' }"
                  >
                    <span class="chart-bar-text">¥{{ formatNumber(month.income) }}</span>
                  </div>
                </div>
                <div class="chart-bar-item">
                  <div
                    class="chart-bar-fill expense"
                    :style="{ width: (month.expense / maxMonthlyValue) * 100 + '%' }"
                  >
                    <span class="chart-bar-text">¥{{ formatNumber(month.expense) }}</span>
                  </div>
                </div>
              </div>
              <div class="chart-bar-amount">¥{{ formatNumber(month.total) }}</div>
            </div>
            
            <div class="chart-legend">
              <div class="legend-item">
                <span class="legend-color income"></span>
                <span>收入</span>
              </div>
              <div class="legend-item">
                <span class="legend-color expense"></span>
                <span>支出</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="section-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">待处理事项</span>
            </div>
          </template>
          
          <div class="pending-items">
            <div class="pending-section">
              <div class="pending-header">
                <el-icon color="#409eff"><Document /></el-icon>
                <span>未过账交易</span>
                <el-link type="primary" @click="router.push('/gl/posting')">5 项</el-link>
              </div>
            </div>
            
            <div class="pending-section">
              <div class="pending-header">
                <el-icon color="#e6a23c"><Warning /></el-icon>
                <span>对账差异</span>
                <el-link type="warning" @click="router.push('/gl/reconcile')">3 项</el-link>
              </div>
            </div>
            
            <div class="pending-section">
              <div class="pending-header">
                <el-icon color="#67c23a"><Checked /></el-icon>
                <span>待审批报销</span>
                <el-link type="success" @click="router.push('/expense/claims')">12 项</el-link>
              </div>
            </div>
            
            <div class="pending-section">
              <div class="pending-header">
                <el-icon color="#f56c6c"><CircleClose /></el-icon>
                <span>待付款账单</span>
                <el-link type="danger" @click="router.push('/ap/payments')">8 项</el-link>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- Recent Transactions -->
    <el-card class="section-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">最近交易</span>
          <el-link type="primary" @click="router.push('/gl/posting')">查看全部</el-link>
        </div>
      </template>
      
      <el-table :data="recentTransactions" style="width: 100%">
        <el-table-column label="日期" width="120">
          <template #default="{ row }">
            {{ row.date }}
          </template>
        </el-table-column>
        
        <el-table-column label="单据号" width="150">
          <template #default="{ row }">
            <el-link type="primary">{{ row.reference }}</el-link>
          </template>
        </el-table-column>
        
        <el-table-column label="描述" min-width="200">
          <template #default="{ row }">
            {{ row.description }}
          </template>
        </el-table-column>
        
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type || 'manual')">
              {{ getTypeLabel(row.type || 'manual') }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="金额" width="120" align="right">
          <template #default="{ row }">
            <span :class="(row.amount || 0) > 0 ? 'text-success' : 'text-danger'">
              {{ (row.amount || 0) > 0 ? '+' : '' }}¥{{ formatNumber(Math.abs(row.amount || 0)) }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status || 'pending')">
              {{ getStatusLabel(row.status || 'pending') }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && recentTransactions.length === 0" description="暂无交易记录" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getDashboardSummary, getRecentTransactions, getMonthlyIncomeExpense, type DashboardStats, type RecentTransaction, type MonthlyIncomeExpense } from '@/api/dashboard'

const router = useRouter()
const loading = ref(false)

const stats = ref<DashboardStats>({
  revenue: 0,
  revenueChange: 0,
  cost: 0,
  costChange: 0,
  profit: 0,
  profitChange: 0,
  cashFlow: 0,
  cashFlowChange: 0,
  receivable: 0,
  payable: 0,
  pendingItems: 0
})

const loadDashboardData = async () => {
  loading.value = true
  try {
    const [summaryData, transactionsData, monthlyDataResponse] = await Promise.all([
      getDashboardSummary(),
      getRecentTransactions(5).catch(() => []), // 如果接口失败，返回空数组
      getMonthlyIncomeExpense().catch(() => []) // 如果接口失败，返回空数组
    ])
    // 转换BigDecimal为number（前端显示）
    stats.value = {
      revenue: Number(summaryData.revenue || 0),
      revenueChange: summaryData.revenueChange || 0,
      cost: Number(summaryData.cost || 0),
      costChange: summaryData.costChange || 0,
      profit: Number(summaryData.profit || 0),
      profitChange: summaryData.profitChange || 0,
      cashFlow: Number(summaryData.cashFlow || 0),
      cashFlowChange: summaryData.cashFlowChange || 0,
      receivable: Number(summaryData.receivable || 0),
      payable: Number(summaryData.payable || 0),
      pendingItems: summaryData.pendingItems || 0
    }
    recentTransactions.value = transactionsData || []
    
    // 转换月度数据
    monthlyData.value = (monthlyDataResponse || []).map(item => ({
      month: item.monthLabel,
      income: Number(item.income || 0),
      expense: Number(item.expense || 0),
      total: Number(item.total || 0)
    }))
  } catch (error: any) {
    const errorMessage = error?.response?.data?.message || error?.message || '加载仪表盘数据失败'
    ElMessage.error(errorMessage)
    console.error('加载仪表盘数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadDashboardData()
})

const monthlyData = ref<Array<{ month: string; income: number; expense: number; total: number }>>([])

const maxMonthlyValue = computed(() => {
  if (monthlyData.value.length === 0) return 1
  const maxIncome = Math.max(...monthlyData.value.map(m => m.income))
  const maxExpense = Math.max(...monthlyData.value.map(m => m.expense))
  return Math.max(maxIncome, maxExpense, 1)
})

const recentTransactions = ref<RecentTransaction[]>([])

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN')
}

const getTypeLabel = (type: string) => {
  const labels: Record<string, string> = {
    rent: '租金',
    purchase: '采购',
    sale: '销售',
    expense: '费用'
  }
  return labels[type] || type
}

const getTypeTagType = (type: string) => {
  const types: Record<string, any> = {
    rent: 'warning',
    purchase: 'info',
    sale: 'success',
    expense: 'danger'
  }
  return types[type] || ''
}

const getStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    pending: '待过账',
    approved: '已审批',
    posted: '已过账'
  }
  return labels[status] || status
}

const getStatusTagType = (status: string) => {
  const types: Record<string, any> = {
    pending: 'warning',
    approved: 'info',
    posted: 'success'
  }
  return types[status] || ''
}
</script>

<style lang="scss" scoped>
.dashboard {
  .page-header {
    margin-bottom: 24px;
    
    h2 {
      margin: 0 0 8px;
      font-size: 24px;
      font-weight: 600;
      color: #303133;
    }
    
    .subtitle {
      margin: 0;
      color: #909399;
    }
  }
  
  .stats-row {
    margin-bottom: 20px;
  }
  
  .stat-card {
    padding: 20px;
    background: white;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
    
    .stat-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 12px;
      
      .stat-label {
        font-size: 14px;
        color: #909399;
      }
    }
    
    .stat-value {
      font-size: 28px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
    }
    
    .stat-footer {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 14px;
    }
  }
  
  .quick-stats {
    margin-bottom: 20px;
  }
  
  .quick-stat-card {
    :deep(.el-card__body) {
      padding: 0;
    }
  }
  
  .quick-stat-item {
    display: flex;
    align-items: center;
    padding: 20px;
    gap: 16px;
    
    .quick-stat-icon {
      width: 56px;
      height: 56px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 8px;
    }
    
    .quick-stat-content {
      flex: 1;
      
      .quick-stat-label {
        font-size: 14px;
        color: #909399;
        margin-bottom: 4px;
      }
      
      .quick-stat-value {
        font-size: 20px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 4px;
      }
      
      .quick-stat-desc {
        font-size: 12px;
        color: #c0c4cc;
      }
    }
  }
  
  .section-card {
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      
      .card-title {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
      }
    }
  }
  
  .quick-actions {
    display: flex;
    gap: 12px;
  }
  
  .chart-container {
    .chart-bar {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 16px;
      
      .chart-bar-label {
        width: 40px;
        font-size: 14px;
        color: #606266;
      }
      
      .chart-bar-values {
        flex: 1;
        
        .chart-bar-item {
          height: 32px;
          background: #f5f7fa;
          border-radius: 4px;
          margin-bottom: 4px;
          overflow: hidden;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          .chart-bar-fill {
            height: 100%;
            display: flex;
            align-items: center;
            padding: 0 12px;
            transition: width 0.3s;
            
            &.income {
              background: #67c23a;
            }
            
            &.expense {
              background: #f56c6c;
            }
            
            .chart-bar-text {
              color: white;
              font-size: 12px;
              font-weight: 500;
            }
          }
        }
      }
      
      .chart-bar-amount {
        width: 100px;
        text-align: right;
        font-size: 14px;
        font-weight: 600;
        color: #303133;
      }
    }
    
    .chart-legend {
      display: flex;
      justify-content: center;
      gap: 24px;
      margin-top: 20px;
      padding-top: 20px;
      border-top: 1px solid #e8e8e8;
      
      .legend-item {
        display: flex;
        align-items: center;
        gap: 8px;
        
        .legend-color {
          width: 12px;
          height: 12px;
          border-radius: 2px;
          
          &.income {
            background: #67c23a;
          }
          
          &.expense {
            background: #f56c6c;
          }
        }
      }
    }
  }
  
  .pending-items {
    .pending-section {
      padding: 16px 0;
      border-bottom: 1px solid #e8e8e8;
      
      &:last-child {
        border-bottom: none;
      }
      
      .pending-header {
        display: flex;
        align-items: center;
        gap: 12px;
        
        span {
          flex: 1;
          font-size: 14px;
          color: #606266;
        }
      }
    }
  }
}
</style>

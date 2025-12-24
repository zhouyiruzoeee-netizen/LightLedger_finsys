<template>
  <div class="reports-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>报表中心</h3>
            <p class="subtitle">生成和查看各类财务报表</p>
          </div>
        </div>
      </template>
      
      <div class="status-bar">
        <div class="status-item">
          <el-icon color="#409eff"><Document /></el-icon>
          <span class="label">本月生成</span>
          <span class="count">12 份</span>
        </div>
        
        <div class="status-item">
          <el-icon color="#67c23a"><View /></el-icon>
          <span class="label">待审核</span>
          <span class="count">3 份</span>
        </div>
        
        <div class="status-item">
          <el-icon color="#909399"><Finished /></el-icon>
          <span class="label">已归档</span>
          <span class="count">156 份</span>
        </div>
        
        <div class="status-item">
          <el-icon color="#e6a23c"><Download /></el-icon>
          <span class="label">定期报表</span>
          <span class="count">5 个</span>
        </div>
      </div>
      
      <div class="report-templates">
        <h4>报表模板</h4>
        
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="template-card">
              <div class="template-icon">
                <el-icon :size="32" color="#409eff"><Tickets /></el-icon>
              </div>
              <div class="template-name">资产负债表</div>
              <div class="template-desc">反映企业在特定日期的财务状况</div>
              <el-button type="primary" size="small" @click="handleViewReport('资产负债表')">查看</el-button>
            </div>
          </el-col>
          
          <el-col :span="6">
            <div class="template-card">
              <div class="template-icon">
                <el-icon :size="32" color="#67c23a"><TrendCharts /></el-icon>
              </div>
              <div class="template-name">利润表</div>
              <div class="template-desc">反映企业一定期间的经营成果</div>
              <el-button type="primary" size="small" @click="handleViewReport('利润表')">查看</el-button>
            </div>
          </el-col>
          
          <el-col :span="6">
            <div class="template-card">
              <div class="template-icon">
                <el-icon :size="32" color="#e6a23c"><Money /></el-icon>
              </div>
              <div class="template-name">现金流量表</div>
              <div class="template-desc">反映企业现金及现金等价物的流入和流出</div>
              <el-button type="primary" size="small" @click="handleViewReport('现金流量表')">查看</el-button>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-card>
    
    <!-- 生成报表弹窗 -->
    <el-dialog
      v-model="generateDialogVisible"
      :title="`生成报表 - ${selectedReportType}`"
      width="800px"
    >
      <div v-loading="loadingAccounts" class="generate-dialog-content">
        <div class="dialog-header">
          <el-alert type="info" :closable="false" style="margin-bottom: 16px">
            <template #title>
              会计科目及关联金额
            </template>
          </el-alert>
        </div>
        
        <el-scrollbar height="400px">
          <el-table :data="flattenAccounts" border stripe>
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column label="科目编码" width="120" prop="code">
              <template #default="{ row }">
                <el-tag>{{ row.code }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="科目名称" min-width="200" prop="name" />
            <el-table-column label="科目类型" width="100" prop="type">
              <template #default="{ row }">
                <el-tag :type="getAccountTypeTagType(row.type)" size="small">
                  {{ getAccountTypeLabel(row.type) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="关联金额" width="150" align="right">
              <template #default="{ row }">
                <span class="amount-value">¥{{ formatNumber(row.balance) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="币种" width="80" prop="currency" />
          </el-table>
        </el-scrollbar>
        
        <div class="dialog-footer-summary">
          <div class="summary-item">
            <span class="summary-label">科目总数：</span>
            <span class="summary-value">{{ flattenAccounts.length }} 个</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">金额合计：</span>
            <span class="summary-value total-amount">¥{{ formatNumber(totalAmount) }}</span>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="generateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmGenerate">确认生成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { Account } from '@/types'
import { getAccountTree } from '@/api/gl/accounts'

const router = useRouter()

const generateDialogVisible = ref(false)
const selectedReportType = ref('')
const loadingAccounts = ref(false)
const accountTree = ref<Account[]>([])

const flattenAccounts = computed(() => {
  const flatten = (accounts: Account[]): Account[] => {
    const result: Account[] = []
    accounts.forEach(account => {
      result.push(account)
      if (account.children && account.children.length > 0) {
        result.push(...flatten(account.children))
      }
    })
    return result
  }
  return flatten(accountTree.value)
})

const totalAmount = computed(() => {
  return flattenAccounts.value.reduce((sum, account) => {
    return sum + (account.balance || 0)
  }, 0)
})

const loadAccounts = async () => {
  try {
    loadingAccounts.value = true
    const data = await getAccountTree()
    accountTree.value = data || []
  } catch (error: any) {
    ElMessage.error('加载会计科目失败')
    console.error('加载会计科目失败:', error)
    accountTree.value = []
  } finally {
    loadingAccounts.value = false
  }
}

const handleGenerate = async (reportType: string) => {
  selectedReportType.value = reportType
  generateDialogVisible.value = true
  if (accountTree.value.length === 0) {
    await loadAccounts()
  }
}

const handleViewReport = (reportType: string) => {
  if (reportType === '资产负债表') {
    router.push('/reports/balance-sheet')
  } else if (reportType === '利润表') {
    router.push('/reports/income-statement')
  } else if (reportType === '现金流量表') {
    router.push('/reports/cash-flow-statement')
  } else {
    ElMessage.info('该报表功能开发中')
  }
}

const confirmGenerate = () => {
  ElMessage.success(`正在生成${selectedReportType.value}...`)
  generateDialogVisible.value = false
}

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN')
}

const getAccountTypeLabel = (type: string) => {
  const labels: Record<string, string> = {
    asset: '资产类',
    liability: '负债类',
    equity: '权益类',
    income: '收入类',
    expense: '费用类'
  }
  return labels[type] || type
}

const getAccountTypeTagType = (type: string) => {
  const types: Record<string, any> = {
    asset: 'success',
    liability: 'warning',
    equity: 'info',
    income: '',
    expense: 'danger'
  }
  return types[type] || ''
}
</script>

<style lang="scss" scoped>
.reports-page {
  .card-header {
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
  
  .status-bar {
    display: flex;
    gap: 40px;
    padding: 20px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 8px;
    margin-bottom: 24px;
    
    .status-item {
      display: flex;
      align-items: center;
      gap: 8px;
      color: white;
      
      .label {
        font-size: 14px;
      }
      
      .count {
        font-size: 18px;
        font-weight: 600;
      }
    }
  }
  
  .report-templates {
    margin-bottom: 32px;
    
    h4 {
      margin: 0 0 16px;
      font-size: 16px;
      font-weight: 600;
    }
    
    .template-card {
      padding: 24px;
      text-align: center;
      border: 1px solid #e8e8e8;
      border-radius: 8px;
      transition: all 0.3s;
      
      &:hover {
        border-color: #409eff;
        box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
      }
      
      .template-icon {
        margin-bottom: 12px;
      }
      
      .template-name {
        margin-bottom: 8px;
        font-size: 16px;
        font-weight: 600;
        color: #303133;
      }
      
      .template-desc {
        margin-bottom: 16px;
        font-size: 13px;
        color: #909399;
        line-height: 1.5;
      }
    }
  }
  
  .generate-dialog-content {
    .dialog-header {
      margin-bottom: 16px;
    }
    
    .dialog-footer-summary {
      display: flex;
      justify-content: flex-end;
      gap: 24px;
      margin-top: 16px;
      padding-top: 16px;
      border-top: 1px solid #e8e8e8;
      
      .summary-item {
        display: flex;
        align-items: center;
        gap: 8px;
        
        .summary-label {
          font-size: 14px;
          color: #606266;
        }
        
        .summary-value {
          font-size: 16px;
          font-weight: 600;
          color: #303133;
          
          &.total-amount {
            color: #409eff;
            font-size: 18px;
          }
        }
      }
    }
    
    .amount-value {
      font-weight: 600;
      color: #303133;
    }
  }
}
</style>

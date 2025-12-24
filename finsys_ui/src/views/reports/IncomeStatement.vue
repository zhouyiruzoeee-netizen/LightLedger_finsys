<template>
  <div class="income-statement-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>利润表</h3>
          <div class="header-actions">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              @change="loadData"
            />
            <el-button type="primary" @click="loadData">生成报表</el-button>
          </div>
        </div>
      </template>

      <div v-loading="loading" class="income-statement-content">
        <div class="report-title">
          <h2>利润表</h2>
          <div class="report-period">
            {{ formatDate(reportData.startDate) }} 至 {{ formatDate(reportData.endDate) }}
          </div>
          <div class="net-profit" :class="{ negative: reportData.netProfit < 0 }">
            净利润: {{ formatNumber(reportData.netProfit) }}
          </div>
        </div>

        <div class="income-statement-table">
          <table>
            <thead>
              <tr>
                <th class="col-item">项目</th>
                <th class="col-amount">金额</th>
              </tr>
            </thead>
            <tbody>
              <tr class="section-header">
                <td class="col-item">一、营业收入</td>
                <td class="col-amount" :class="{ negative: reportData.operatingIncome < 0 }">
                  {{ formatNumber(reportData.operatingIncome) }}
                </td>
              </tr>
              <tr>
                <td class="col-item item-indent">减: 营业成本</td>
                <td class="col-amount">{{ formatNumber(reportData.operatingCost) }}</td>
              </tr>
              <tr>
                <td class="col-item item-indent">销售费用</td>
                <td class="col-amount">{{ formatNumber(reportData.sellingExpenses) }}</td>
              </tr>
              <tr>
                <td class="col-item item-indent">管理费用</td>
                <td class="col-amount">{{ formatNumber(reportData.adminExpenses) }}</td>
              </tr>
              <tr>
                <td class="col-item item-indent">财务费用</td>
                <td class="col-amount">{{ formatNumber(reportData.financialExpenses) }}</td>
              </tr>
              <tr class="section-header">
                <td class="col-item">二、营业利润</td>
                <td class="col-amount" :class="{ negative: reportData.operatingProfit < 0 }">
                  {{ formatNumber(reportData.operatingProfit) }}
                </td>
              </tr>
              <tr>
                <td class="col-item item-indent">加: 营业外收入</td>
                <td class="col-amount">{{ formatNumber(reportData.nonOperatingIncome) }}</td>
              </tr>
              <tr>
                <td class="col-item item-indent">减: 营业外支出</td>
                <td class="col-amount">{{ formatNumber(reportData.nonOperatingExpenses) }}</td>
              </tr>
              <tr class="section-header">
                <td class="col-item">三、利润总额</td>
                <td class="col-amount" :class="{ negative: reportData.totalProfit < 0 }">
                  {{ formatNumber(reportData.totalProfit) }}
                </td>
              </tr>
              <tr>
                <td class="col-item item-indent">减: 所得税费用</td>
                <td class="col-amount">{{ formatNumber(reportData.incomeTax) }}</td>
              </tr>
              <tr class="section-header total-row">
                <td class="col-item">四、净利润</td>
                <td class="col-amount" :class="{ negative: reportData.netProfit < 0 }">
                  {{ formatNumber(reportData.netProfit) }}
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getIncomeStatement, type IncomeStatementData } from '@/api/reports'

const loading = ref(false)
const dateRange = ref<[string, string]>([
  new Date(new Date().getFullYear(), 0, 1).toISOString().split('T')[0],
  new Date().toISOString().split('T')[0]
])
const reportData = ref<IncomeStatementData>({
  startDate: '',
  endDate: '',
  operatingIncome: 0,
  operatingCost: 0,
  sellingExpenses: 0,
  adminExpenses: 0,
  financialExpenses: 0,
  operatingProfit: 0,
  nonOperatingIncome: 0,
  nonOperatingExpenses: 0,
  totalProfit: 0,
  incomeTax: 0,
  netProfit: 0
})

const loadData = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) {
    return
  }
  
  try {
    loading.value = true
    const data = await getIncomeStatement(dateRange.value[0], dateRange.value[1])
    reportData.value = data
  } catch (error: any) {
    ElMessage.error(error.message || '加载利润表失败')
    console.error('加载利润表失败:', error)
  } finally {
    loading.value = false
  }
}

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.income-statement-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    h3 {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
    }
    
    .header-actions {
      display: flex;
      gap: 12px;
    }
  }

  .income-statement-content {
    .report-title {
      text-align: center;
      margin-bottom: 24px;
      
      h2 {
        margin: 0 0 8px;
        font-size: 20px;
        font-weight: 600;
      }
      
      .report-period {
        font-size: 14px;
        color: #606266;
        margin-bottom: 8px;
      }
      
      .net-profit {
        font-size: 16px;
        font-weight: 600;
        color: #67c23a;
        
        &.negative {
          color: #f56c6c;
        }
      }
    }

    .income-statement-table {
      table {
        width: 100%;
        border-collapse: collapse;
        
        th, td {
          padding: 12px;
          text-align: left;
          border: 1px solid #e8e8e8;
        }
        
        th {
          background-color: #f5f7fa;
          font-weight: 600;
          text-align: center;
        }
        
        .col-item {
          width: 70%;
        }
        
        .col-amount {
          width: 30%;
          text-align: right;
          
          &.negative {
            color: #409eff;
          }
        }
        
        .item-indent {
          padding-left: 24px;
        }
        
        .section-header {
          background-color: #f5f7fa;
          font-weight: 600;
        }
        
        .total-row {
          font-weight: 700;
          font-size: 16px;
          background-color: #e8f4fd;
        }
      }
    }
  }
}
</style>


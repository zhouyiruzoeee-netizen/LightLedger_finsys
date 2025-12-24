<template>
  <div class="cash-flow-statement-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>现金流量表</h3>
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

      <div v-loading="loading" class="cash-flow-statement-content">
        <div class="report-title">
          <h2>现金流量表</h2>
          <div class="report-period">
            {{ formatDate(reportData.startDate) }} 至 {{ formatDate(reportData.endDate) }}
          </div>
          <div class="net-cash-increase">
            现金净增: {{ formatNumber(reportData.netCashIncrease) }}
          </div>
        </div>

        <div class="cash-flow-statement-table">
          <table>
            <thead>
              <tr>
                <th class="col-item">项目</th>
                <th class="col-amount">金额</th>
              </tr>
            </thead>
            <tbody>
              <tr class="section-header">
                <td class="col-item">一、经营活动</td>
                <td class="col-amount"></td>
              </tr>
              <tr v-for="(item, idx) in reportData.operating" :key="'operating-' + idx">
                <td class="col-item item-indent">{{ item.name }}</td>
                <td class="col-amount" :class="{ negative: item.amount < 0 }">
                  {{ formatNumber(item.amount) }}
                </td>
              </tr>
              <tr class="section-total">
                <td class="col-item">经营活动产生的现金流量净额</td>
                <td class="col-amount" :class="{ negative: reportData.netOperatingCashFlow < 0 }">
                  {{ formatNumber(reportData.netOperatingCashFlow) }}
                </td>
              </tr>
              
              <tr class="section-header">
                <td class="col-item">二、投资活动</td>
                <td class="col-amount"></td>
              </tr>
              <tr v-for="(item, idx) in reportData.investing" :key="'investing-' + idx">
                <td class="col-item item-indent">{{ item.name }}</td>
                <td class="col-amount" :class="{ negative: item.amount < 0 }">
                  {{ formatNumber(item.amount) }}
                </td>
              </tr>
              <tr class="section-total">
                <td class="col-item">投资活动产生的现金流量净额</td>
                <td class="col-amount" :class="{ negative: reportData.netInvestingCashFlow < 0 }">
                  {{ formatNumber(reportData.netInvestingCashFlow) }}
                </td>
              </tr>
              
              <tr class="section-header">
                <td class="col-item">三、筹资活动</td>
                <td class="col-amount"></td>
              </tr>
              <tr v-for="(item, idx) in reportData.financing" :key="'financing-' + idx">
                <td class="col-item item-indent">{{ item.name }}</td>
                <td class="col-amount" :class="{ negative: item.amount < 0 }">
                  {{ formatNumber(item.amount) }}
                </td>
              </tr>
              <tr class="section-total">
                <td class="col-item">筹资活动产生的现金流量净额</td>
                <td class="col-amount" :class="{ negative: reportData.netFinancingCashFlow < 0 }">
                  {{ formatNumber(reportData.netFinancingCashFlow) }}
                </td>
              </tr>
              
              <tr class="section-header">
                <td class="col-item">四、现金及现金等价物净增加情况</td>
                <td class="col-amount"></td>
              </tr>
              <tr>
                <td class="col-item item-indent">现金及现金等价物净增加额</td>
                <td class="col-amount" :class="{ negative: reportData.netCashIncrease < 0 }">
                  {{ formatNumber(reportData.netCashIncrease) }}
                </td>
              </tr>
              <tr>
                <td class="col-item item-indent">期初现金及现金等价物余额</td>
                <td class="col-amount" :class="{ negative: reportData.beginningCash < 0 }">
                  {{ formatNumber(reportData.beginningCash) }}
                </td>
              </tr>
              <tr class="total-row">
                <td class="col-item item-indent">期末现金及现金等价物余额</td>
                <td class="col-amount" :class="{ negative: reportData.endingCash < 0 }">
                  {{ formatNumber(reportData.endingCash) }}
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
import { getCashFlowStatement, type CashFlowStatementData } from '@/api/reports'

const loading = ref(false)
const dateRange = ref<[string, string]>([
  new Date(new Date().getFullYear(), 0, 1).toISOString().split('T')[0],
  new Date().toISOString().split('T')[0]
])
const reportData = ref<CashFlowStatementData>({
  startDate: '',
  endDate: '',
  operating: [],
  netOperatingCashFlow: 0,
  investing: [],
  netInvestingCashFlow: 0,
  financing: [],
  netFinancingCashFlow: 0,
  netCashIncrease: 0,
  beginningCash: 0,
  endingCash: 0
})

const loadData = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) {
    return
  }
  
  try {
    loading.value = true
    const data = await getCashFlowStatement(dateRange.value[0], dateRange.value[1])
    reportData.value = data
  } catch (error: any) {
    ElMessage.error(error.message || '加载现金流量表失败')
    console.error('加载现金流量表失败:', error)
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
.cash-flow-statement-page {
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

  .cash-flow-statement-content {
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
      
      .net-cash-increase {
        font-size: 16px;
        font-weight: 600;
        color: #67c23a;
      }
    }

    .cash-flow-statement-table {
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
            color: #f56c6c;
          }
        }
        
        .item-indent {
          padding-left: 24px;
        }
        
        .section-header {
          background-color: #f5f7fa;
          font-weight: 600;
        }
        
        .section-total {
          font-weight: 600;
          background-color: #fafafa;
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


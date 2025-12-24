<template>
  <div class="balance-sheet-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>资产负债表</h3>
          <div class="header-actions">
            <el-date-picker
              v-model="reportDate"
              type="date"
              placeholder="选择报表日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              @change="loadData"
            />
            <el-button type="primary" @click="loadData">生成报表</el-button>
          </div>
        </div>
      </template>

      <div v-loading="loading" class="balance-sheet-content">
        <div class="report-title">
          <h2>资产负债表</h2>
          <div class="report-date">报表日期: {{ formatDate(reportData.reportDate) }}</div>
          <div class="report-status" :class="{ balanced: reportData.balanced }">
            {{ reportData.balanced ? '平衡' : '不平衡' }}
          </div>
        </div>

        <div class="balance-sheet-table">
          <table>
            <thead>
              <tr>
                <th class="col-asset">资产</th>
                <th class="col-amount">金额</th>
                <th class="col-liability">负债及所有者权益</th>
                <th class="col-amount">金额</th>
              </tr>
            </thead>
            <tbody>
              <template v-for="(assetSection, assetIdx) in reportData.assets" :key="'asset-' + assetIdx">
                <tr class="section-header">
                  <td class="col-asset">{{ assetSection.name }}</td>
                  <td class="col-amount"></td>
                  <td class="col-liability" v-if="assetIdx === 0">
                    {{ reportData.liabilities[0]?.name || '' }}
                  </td>
                  <td class="col-amount" v-if="assetIdx === 0"></td>
                  <td class="col-liability" v-if="assetIdx === 1">
                    {{ reportData.liabilities[1]?.name || '' }}
                  </td>
                  <td class="col-amount" v-if="assetIdx === 1"></td>
                </tr>
                <template v-for="(item, itemIdx) in assetSection.items" :key="'item-' + itemIdx">
                  <tr>
                    <td class="col-asset item-indent">{{ item.name }}</td>
                    <td class="col-amount">{{ formatNumber(item.amount) }}</td>
                    <td class="col-liability" v-if="itemIdx < (reportData.liabilities[assetIdx]?.items?.length || 0)">
                      {{ reportData.liabilities[assetIdx]?.items[itemIdx]?.name || '' }}
                    </td>
                    <td class="col-amount" v-if="itemIdx < (reportData.liabilities[assetIdx]?.items?.length || 0)">
                      {{ formatNumber(reportData.liabilities[assetIdx]?.items[itemIdx]?.amount || 0) }}
                    </td>
                    <template v-else>
                      <td class="col-liability"></td>
                      <td class="col-amount"></td>
                    </template>
                  </tr>
                </template>
                <tr class="section-total">
                  <td class="col-asset">{{ assetSection.name }}合计</td>
                  <td class="col-amount">{{ formatNumber(assetSection.amount) }}</td>
                  <td class="col-liability" v-if="assetIdx === 0">
                    {{ reportData.liabilities[0]?.name }}合计
                  </td>
                  <td class="col-amount" v-if="assetIdx === 0">
                    {{ formatNumber(reportData.liabilities[0]?.amount || 0) }}
                  </td>
                  <td class="col-liability" v-if="assetIdx === 1">
                    {{ reportData.liabilities[1]?.name }}合计
                  </td>
                  <td class="col-amount" v-if="assetIdx === 1">
                    {{ formatNumber(reportData.liabilities[1]?.amount || 0) }}
                  </td>
                </tr>
              </template>
              
              <!-- 所有者权益 -->
              <tr class="section-header">
                <td class="col-asset"></td>
                <td class="col-amount"></td>
                <td class="col-liability">所有者权益</td>
                <td class="col-amount"></td>
              </tr>
              <tr v-for="(equityItem, equityIdx) in reportData.equity" :key="'equity-' + equityIdx">
                <td class="col-asset"></td>
                <td class="col-amount"></td>
                <td class="col-liability item-indent">{{ equityItem.name }}</td>
                <td class="col-amount">{{ formatNumber(equityItem.amount) }}</td>
              </tr>
              
              <!-- 总计 -->
              <tr class="total-row">
                <td class="col-asset">资产总计</td>
                <td class="col-amount">{{ formatNumber(reportData.totalAssets) }}</td>
                <td class="col-liability">负债及所有者权益总计</td>
                <td class="col-amount">{{ formatNumber(reportData.totalLiabilities + reportData.totalEquity) }}</td>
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
import { getBalanceSheet, type BalanceSheetData } from '@/api/reports'

const loading = ref(false)
const reportDate = ref(new Date().toISOString().split('T')[0])
const reportData = ref<BalanceSheetData>({
  reportDate: '',
  assets: [],
  totalAssets: 0,
  liabilities: [],
  totalLiabilities: 0,
  equity: [],
  totalEquity: 0,
  balanced: false
})

const loadData = async () => {
  try {
    loading.value = true
    const data = await getBalanceSheet(reportDate.value)
    reportData.value = data
  } catch (error: any) {
    ElMessage.error(error.message || '加载资产负债表失败')
    console.error('加载资产负债表失败:', error)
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
.balance-sheet-page {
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

  .balance-sheet-content {
    .report-title {
      text-align: center;
      margin-bottom: 24px;
      
      h2 {
        margin: 0 0 8px;
        font-size: 20px;
        font-weight: 600;
      }
      
      .report-date {
        font-size: 14px;
        color: #606266;
        margin-bottom: 8px;
      }
      
      .report-status {
        font-size: 14px;
        font-weight: 600;
        color: #f56c6c;
        
        &.balanced {
          color: #67c23a;
        }
      }
    }

    .balance-sheet-table {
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
        
        .col-asset {
          width: 30%;
        }
        
        .col-liability {
          width: 30%;
        }
        
        .col-amount {
          width: 20%;
          text-align: right;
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


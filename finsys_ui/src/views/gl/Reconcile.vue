<template>
  <div class="reconcile-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>对账</h3>
            <p class="subtitle">选择科目与对账日期,核对流水明细</p>
          </div>
        </div>
      </template>

      <div class="reconcile-layout">
        <!-- 左侧：科目树 -->
        <div class="left-panel">
          <div class="panel-header">
            <h4>会计科目</h4>
          </div>
          <el-input
            v-model="searchKeyword"
            placeholder="搜索科目..."
            prefix-icon="Search"
            style="margin-bottom: 16px"
            clearable
          />
          <el-scrollbar height="calc(100vh - 280px)">
            <el-tree
              v-loading="loadingAccounts"
              ref="treeRef"
              :data="accountTree"
              :props="treeProps"
              node-key="id"
              default-expand-all
              :expand-on-click-node="false"
              :highlight-current="true"
              @node-click="handleAccountNodeClick"
            >
              <template #default="{ node, data }">
                <div class="tree-node">
                  <div class="tree-node-content">
                    <span class="tree-node-code">{{ data.code }}</span>
                    <span class="tree-node-name">{{ data.name }}</span>
                  </div>
                  <div class="tree-node-balance">
                    ¥{{ formatNumber(data.balance || 0) }}
                  </div>
                </div>
              </template>
            </el-tree>
          </el-scrollbar>
        </div>

        <!-- 右侧：对账详情 -->
        <div class="right-panel">
          <!-- 对账表单 -->
          <el-form
            ref="formRef"
            :model="formData"
            label-width="140px"
            style="margin-bottom: 20px"
          >
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="对账日期">
                  <el-date-picker
                    v-model="formData.reconcileDate"
                    type="date"
                    placeholder="选择对账日期"
                    style="width: 100%"
                    format="YYYY/MM/DD"
                    value-format="YYYY-MM-DD"
                    @change="handleDateChange"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="对账单期末余额">
                  <el-input-number
                    v-model="formData.endingBalance"
                    :precision="2"
                    :step="100"
                    controls-position="right"
                    style="width: 100%"
                    @change="handleBalanceChange"
                  />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>

          <!-- 余额汇总卡片 -->
          <div class="balance-cards" v-if="formData.accountId">
            <el-card class="balance-card">
              <div class="balance-item">
                <span class="label">期初余额</span>
                <span class="value">¥{{ formatNumber(reconcileData.beginningBalance || 0) }}</span>
              </div>
              <div class="balance-item">
                <span class="label">对账单期末余额</span>
                <span class="value ending-balance">¥{{ formatNumber(formData.endingBalance || 0) }}</span>
              </div>
            </el-card>

            <el-card class="balance-card">
              <div class="balance-item">
                <span class="label">已选交易发生额</span>
                <span class="value">¥{{ formatNumber(selectedAmount) }}</span>
              </div>
              <div class="balance-item">
                <span class="label">{{ selectedCount }}笔已勾选</span>
              </div>
              <div class="balance-item difference" v-if="Math.abs(difference) > 0.01">
                <el-icon><Warning /></el-icon>
                <span class="label">差额</span>
                <span class="value" :class="difference > 0 ? 'positive' : 'negative'">
                  ¥{{ formatNumber(Math.abs(difference)) }}
                </span>
              </div>
              <div class="balance-item difference" v-else>
                <el-icon color="#67c23a"><CircleCheck /></el-icon>
                <span class="label">差额</span>
                <span class="value">¥0.00</span>
              </div>
              <div class="formula">
                计算余额-对账单期末 = 差额
              </div>
            </el-card>
          </div>

          <!-- 交易明细 -->
          <div class="transaction-section" v-if="formData.accountId">
            <div class="section-header">
              <h4>交易明细（包含借贷双方）</h4>
              <span class="transaction-count">{{ transactionDetails.length }}笔</span>
            </div>

            <el-table
              v-loading="loading"
              :data="transactionDetails"
              border
              style="width: 100%"
              row-key="id"
              :default-expand-all="false"
            >
              <el-table-column type="expand">
                <template #default="{ row }">
                  <div class="split-details">
                    <div class="split-header">
                      <span class="split-title">借贷分录明细</span>
                      <el-tag 
                        :type="row.isBalanced ? 'success' : 'danger'"
                        size="small"
                      >
                        {{ row.isBalanced ? '✓ 平衡' : '✗ 不平衡' }}
                      </el-tag>
                      <span class="split-total">
                        借方合计: ¥{{ formatNumber(row.totalDebit || 0) }} | 
                        贷方合计: ¥{{ formatNumber(row.totalCredit || 0) }}
                      </span>
                    </div>
                    <el-table
                      :data="row.splits || []"
                      border
                      size="small"
                      style="margin-top: 12px"
                    >
                      <el-table-column label="科目编码" prop="accountCode" width="120" />
                      <el-table-column label="科目名称" prop="accountName" />
                      <el-table-column label="描述" prop="description" />
                      <el-table-column label="借方" width="120" align="right">
                        <template #default="{ row: split }">
                          <span v-if="split.debit > 0" :class="{ 'selected-account': split.isSelectedAccount }">
                            ¥{{ formatNumber(split.debit) }}
                          </span>
                          <span v-else>-</span>
                        </template>
                      </el-table-column>
                      <el-table-column label="贷方" width="120" align="right">
                        <template #default="{ row: split }">
                          <span v-if="split.credit > 0" :class="{ 'selected-account': split.isSelectedAccount }">
                            ¥{{ formatNumber(split.credit) }}
                          </span>
                          <span v-else>-</span>
                        </template>
                      </el-table-column>
                    </el-table>
                  </div>
                </template>
              </el-table-column>
              <el-table-column type="selection" width="55" />
              <el-table-column label="日期" width="120">
                <template #default="{ row }">
                  {{ formatDate(row.date) }}
                </template>
              </el-table-column>
              <el-table-column label="参考号" prop="reference" width="150" />
              <el-table-column label="描述" prop="description" />
              <el-table-column label="借方" width="120" align="right">
                <template #default="{ row }">
                  <span v-if="row.debit > 0">¥{{ formatNumber(row.debit) }}</span>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <el-table-column label="贷方" width="120" align="right">
                <template #default="{ row }">
                  <span v-if="row.credit > 0">¥{{ formatNumber(row.credit) }}</span>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <el-table-column label="平衡状态" width="100" align="center">
                <template #default="{ row }">
                  <el-tag 
                    :type="row.isBalanced ? 'success' : 'danger'"
                    size="small"
                  >
                    {{ row.isBalanced ? '平衡' : '不平衡' }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 空状态 -->
          <el-empty 
            v-if="!formData.accountId" 
            description="请从左侧选择科目开始对账"
            :image-size="120"
          />

          <!-- 操作按钮 -->
          <div class="reconcile-actions" v-if="formData.accountId">
            <el-button @click="handleCancel">取消</el-button>
            <el-button 
              type="primary" 
              @click="handleConfirm"
              :disabled="Math.abs(difference) > 0.01 || !formData.accountId || !formData.reconcileDate"
            >
              确认
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Warning, CircleCheck } from '@element-plus/icons-vue'
import { getAccountTree } from '@/api/gl/accounts'
import { getReconcileData, confirmReconciliation } from '@/api/gl/reconcile'
import type { Account } from '@/types'

const router = useRouter()
const formRef = ref()
const treeRef = ref()
const loading = ref(false)
const loadingAccounts = ref(false)
const searchKeyword = ref('')
const accountTree = ref<Account[]>([])
const transactionDetails = ref<any[]>([])
const selectedTransactions = ref<any[]>([])

const treeProps = {
  children: 'children',
  label: 'name'
}

const formData = ref({
  accountId: '',
  reconcileDate: new Date().toISOString().split('T')[0],
  endingBalance: 0
})

const reconcileData = ref({
  beginningBalance: 0,
  calculatedBalance: 0,
  difference: 0
})

// 计算已选交易发生额
const selectedAmount = computed(() => {
  return selectedTransactions.value.reduce((sum, item) => {
    // 借方增加余额，贷方减少余额
    return sum + (item.debit || 0) - (item.credit || 0)
  }, 0)
})

// 计算已选数量
const selectedCount = computed(() => {
  return selectedTransactions.value.length
})

// 计算余额
const calculatedBalance = computed(() => {
  return (reconcileData.value.beginningBalance || 0) + selectedAmount.value
})

// 计算差额
const difference = computed(() => {
  return calculatedBalance.value - (formData.value.endingBalance || 0)
})

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const formatDate = (date: string | Date) => {
  if (!date) return '-'
  const d = typeof date === 'string' ? new Date(date) : date
  return d.toISOString().split('T')[0]
}

// 加载科目树
const loadAccountTree = async () => {
  try {
    loadingAccounts.value = true
    const data = await getAccountTree()
    accountTree.value = data || []
  } catch (error) {
    console.error('加载科目树失败:', error)
    ElMessage.error('加载科目树失败')
  } finally {
    loadingAccounts.value = false
  }
}

// 科目树节点点击
const handleAccountNodeClick = async (data: Account) => {
  formData.value.accountId = String(data.id)
  if (formData.value.reconcileDate) {
    await loadReconcileData()
  }
}

// 日期改变
const handleDateChange = async () => {
  if (!formData.value.accountId || !formData.value.reconcileDate) {
    return
  }
  await loadReconcileData()
}

// 余额改变
const handleBalanceChange = () => {
  // 自动计算差额
}

// 加载对账数据
const loadReconcileData = async () => {
  if (!formData.value.accountId || !formData.value.reconcileDate) {
    transactionDetails.value = []
    reconcileData.value = {
      beginningBalance: 0,
      calculatedBalance: 0,
      difference: 0
    }
    return
  }

  try {
    loading.value = true
    const data = await getReconcileData(formData.value.accountId, formData.value.reconcileDate)
    
    reconcileData.value = {
      beginningBalance: Number(data.data.beginningBalance || 0),
      calculatedBalance: 0,
      difference: 0
    }
    
    transactionDetails.value = (data.data.transactionDetails || []).map((item: any) => ({
      ...item,
      debit: Number(item.debit || 0),
      credit: Number(item.credit || 0),
      isBalanced: item.isBalanced !== false,
      totalDebit: Number(item.totalDebit || 0),
      totalCredit: Number(item.totalCredit || 0),
      splits: (item.splits || []).map((split: any) => ({
        ...split,
        debit: Number(split.debit || 0),
        credit: Number(split.credit || 0)
      }))
    }))
    
    // 清空选择
    selectedTransactions.value = []
  } catch (error: any) {
    ElMessage.error(error.message || '加载对账数据失败')
    console.error('加载对账数据失败:', error)
    transactionDetails.value = []
  } finally {
    loading.value = false
  }
}

// 选择改变
const handleSelectionChange = (selection: any[]) => {
  selectedTransactions.value = selection
}

// 取消
const handleCancel = () => {
  router.back()
}

// 确认对账
const handleConfirm = async () => {
  if (Math.abs(difference.value) > 0.01) {
    ElMessage.warning('差额不为0，无法确认对账')
    return
  }

  if (!formData.value.accountId || !formData.value.reconcileDate) {
    ElMessage.warning('请选择科目和对账日期')
    return
  }

  try {
    await ElMessageBox.confirm('确认对账操作？', '确认对账', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const selectedSplitIds = selectedTransactions.value.map(item => Number(item.splitId))
    
    await confirmReconciliation({
      accountId: formData.value.accountId,
      reconcileDate: formData.value.reconcileDate,
      endingBalance: formData.value.endingBalance,
      selectedSplitIds: selectedSplitIds
    })

    ElMessage.success('对账确认成功')
    router.push('/gl/accounts')
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '对账确认失败')
      console.error('对账确认失败:', error)
    }
  }
}

onMounted(() => {
  loadAccountTree()
})
</script>

<style lang="scss" scoped>
.reconcile-page {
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

  .reconcile-layout {
    display: flex;
    gap: 20px;
    min-height: 600px;

    .left-panel {
      width: 300px;
      flex-shrink: 0;
      border-right: 1px solid #e8e8e8;
      padding-right: 20px;

      .panel-header {
        margin-bottom: 16px;
        
        h4 {
          margin: 0;
          font-size: 16px;
          font-weight: 600;
        }
      }

      .tree-node {
        display: flex;
        justify-content: space-between;
        align-items: center;
        width: 100%;
        padding: 4px 0;

        .tree-node-content {
          flex: 1;
          display: flex;
          align-items: center;
          gap: 8px;

          .tree-node-code {
            font-weight: 500;
            color: #606266;
            font-size: 13px;
          }

          .tree-node-name {
            color: #303133;
            font-size: 14px;
          }
        }

        .tree-node-balance {
          font-size: 12px;
          color: #909399;
          margin-left: 8px;
        }
      }
    }

    .right-panel {
      flex: 1;
      min-width: 0;
    }
  }

  .balance-cards {
    display: flex;
    gap: 20px;
    margin: 24px 0;

    .balance-card {
      flex: 1;

      .balance-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 12px 0;
        border-bottom: 1px solid #f0f0f0;

        &:last-child {
          border-bottom: none;
        }

        .label {
          color: #606266;
          font-size: 14px;
        }

        .value {
          font-size: 16px;
          font-weight: 600;
          color: #303133;

          &.ending-balance {
            color: #409eff;
          }

          &.positive {
            color: #67c23a;
          }

          &.negative {
            color: #f56c6c;
          }
        }

        &.difference {
          padding-top: 16px;
          margin-top: 8px;
          border-top: 2px solid #e8e8e8;
        }
      }

      .formula {
        margin-top: 12px;
        padding-top: 12px;
        border-top: 1px solid #f0f0f0;
        font-size: 12px;
        color: #909399;
        text-align: center;
      }
    }
  }

  .transaction-section {
    margin-top: 24px;

    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;

      h4 {
        margin: 0;
        font-size: 16px;
        font-weight: 600;
      }

      .transaction-count {
        color: #909399;
        font-size: 14px;
      }
    }

    .split-details {
      padding: 12px;
      background-color: #fafafa;

      .split-header {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 8px;

        .split-title {
          font-weight: 600;
          color: #303133;
        }

        .split-total {
          margin-left: auto;
          font-size: 12px;
          color: #606266;
        }
      }

      .selected-account {
        color: #409eff;
        font-weight: 600;
      }
    }
  }

  .reconcile-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    padding-top: 20px;
    margin-top: 24px;
    border-top: 1px solid #e8e8e8;
  }
}
</style>

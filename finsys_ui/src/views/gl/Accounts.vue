<template>
  <div class="accounts-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>会计科目</h3>
            <p class="subtitle">管理企业会计科目体系</p>
          </div>
          <el-button type="primary" icon="Plus" @click="handleAdd">
            新增科目
          </el-button>
        </div>
      </template>
      
      <div class="content-layout">
        <div class="left-panel">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索会计科目编码或名称..."
            prefix-icon="Search"
            style="margin-bottom: 16px"
          />
          
          <el-scrollbar height="calc(100vh - 320px)">
            <el-tree
              v-loading="loading"
              ref="treeRef"
              :data="accountTree"
              :props="treeProps"
              node-key="id"
              default-expand-all
              :expand-on-click-node="false"
              @node-click="handleNodeClick"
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
        
        <div class="right-panel">
          <div v-if="selectedAccount" class="account-detail">
            <div class="detail-header">
              <h4>科目详情</h4>
              <div class="detail-actions">
                <el-button icon="Edit" size="small" @click="handleEdit">编辑</el-button>
                <el-button icon="Delete" size="small" type="danger" @click="handleDelete">删除</el-button>
              </div>
            </div>
            
            <el-descriptions :column="1" border>
              <el-descriptions-item label="科目编码">
                <el-tag>{{ selectedAccount.code }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="科目名称">
                {{ selectedAccount.name }}
              </el-descriptions-item>
              <el-descriptions-item label="科目类型">
                {{ getTypeLabel(selectedAccount.type) }}
              </el-descriptions-item>
              <el-descriptions-item label="币种">
                {{ selectedAccount.currency }}
              </el-descriptions-item>
              <el-descriptions-item label="上级科目">
                {{ selectedAccount.parentId ? getParentName(selectedAccount.parentId) : '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="金额">
                <span class="amount-value">¥{{ formatNumber(selectedAccount.balance || 0) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="selectedAccount.status === 'active' ? 'success' : 'info'">
                  {{ selectedAccount.status === 'active' ? '启用' : '禁用' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
            
            <div class="detail-footer">
              <el-button type="primary" icon="Document" @click="showTransactions">
                显示详情信息
              </el-button>
            </div>
          </div>
          
          <el-empty v-else description="请选择一个科目查看详情" />
        </div>
      </div>
    </el-card>
    
    <!-- Add/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="科目编码" prop="code">
          <el-input v-model="formData.code" placeholder="请输入科目编码" />
        </el-form-item>
        
        <el-form-item label="科目名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入科目名称" />
        </el-form-item>
        
        <el-form-item label="科目类型" prop="type">
          <el-select v-model="formData.type" placeholder="请选择科目类型" style="width: 100%">
            <el-option label="资产类" value="asset" />
            <el-option label="负债类" value="liability" />
            <el-option label="权益类" value="equity" />
            <el-option label="收入类" value="income" />
            <el-option label="费用类" value="expense" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="上级科目">
          <el-tree-select
            v-model="formData.parentId"
            :data="accountTree"
            :props="treeProps"
            check-strictly
            placeholder="请选择上级科目（可选）"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="币种" prop="currency">
          <el-select v-model="formData.currency" placeholder="请选择币种" style="width: 100%">
            <el-option label="人民币 (CNY)" value="CNY" />
            <el-option label="美元 (USD)" value="USD" />
            <el-option label="欧元 (EUR)" value="EUR" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 交易详情对话框 -->
    <el-dialog
      v-model="transactionsDialogVisible"
      :title="`科目交易记录 - ${selectedAccount?.code} ${selectedAccount?.name}`"
      width="1000px"
    >
      <el-alert
        title="说明"
        type="info"
        :closable="false"
        style="margin-bottom: 16px"
      >
        显示所有涉及该科目的交易，点击展开可查看每笔交易的完整借贷分录
      </el-alert>
      
      <el-table
        v-loading="loadingTransactions"
        :data="transactions"
        border
        style="width: 100%"
        row-key="id"
        :default-expand-all="false"
      >
        <el-table-column type="expand">
          <template #default="{ row }">
            <div style="padding: 12px; background-color: #fafafa;">
              <div style="font-weight: 600; margin-bottom: 8px; color: #303133;">
                借贷分录明细
              </div>
              <el-table
                :data="row.items || []"
                border
                size="small"
              >
                <el-table-column label="科目编码" prop="accountCode" width="120" />
                <el-table-column label="科目名称" prop="accountName" min-width="150">
                  <template #default="{ row: item }">
                    <span :style="{ color: isCurrentAccount(item.accountId) ? '#409eff' : '', fontWeight: isCurrentAccount(item.accountId) ? '600' : 'normal' }">
                      {{ item.accountName }}
                      <el-tag v-if="isCurrentAccount(item.accountId)" size="small" type="primary" style="margin-left: 4px">当前科目</el-tag>
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="描述" prop="description" min-width="150" />
                <el-table-column label="借方" width="120" align="right">
                  <template #default="{ row: item }">
                    <span v-if="item.debit > 0" :style="{ color: isCurrentAccount(item.accountId) ? '#409eff' : '', fontWeight: isCurrentAccount(item.accountId) ? '600' : 'normal' }">
                      ¥{{ formatNumber(item.debit) }}
                    </span>
                    <span v-else>-</span>
                  </template>
                </el-table-column>
                <el-table-column label="贷方" width="120" align="right">
                  <template #default="{ row: item }">
                    <span v-if="item.credit > 0" :style="{ color: isCurrentAccount(item.accountId) ? '#409eff' : '', fontWeight: isCurrentAccount(item.accountId) ? '600' : 'normal' }">
                      ¥{{ formatNumber(item.credit) }}
                    </span>
                    <span v-else>-</span>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="日期" width="120">
          <template #default="{ row }">
            {{ row.date }}
          </template>
        </el-table-column>
        <el-table-column label="参考号" prop="reference" width="150" />
        <el-table-column label="摘要" prop="description" min-width="150" />
        <el-table-column label="借方合计" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.items?.reduce((sum, item) => sum + (Number(item.debit) || 0), 0) || 0) }}
          </template>
        </el-table-column>
        <el-table-column label="贷方合计" width="120" align="right">
          <template #default="{ row }">
            ¥{{ formatNumber(row.items?.reduce((sum, item) => sum + (Number(item.credit) || 0), 0) || 0) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'posted' ? 'success' : row.status === 'pending' ? 'warning' : 'info'">
              {{ row.status === 'posted' ? '已过账' : row.status === 'pending' ? '待过账' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleMakeJournal(row)">
              做分录
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onActivated } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import type { Account } from '@/types'
import { getAccountTree, createAccount, updateAccount, deleteAccount, getAccountTransactions } from '@/api/gl/accounts'

const router = useRouter()
const searchKeyword = ref('')
const treeRef = ref()
const formRef = ref<FormInstance>()
const dialogVisible = ref(false)
const dialogTitle = ref('新增科目')
const selectedAccount = ref<Account | null>(null)
const loading = ref(false)

const treeProps = {
  children: 'children',
  label: 'name'
}

const accountTree = ref<Account[]>([])

const loadAccounts = async () => {
  try {
    loading.value = true
    const data = await getAccountTree()
    console.log('获取到的科目树数据:', data)
    console.log('科目数量:', data?.length)
    
    // 打印部分科目余额用于调试
    if (data && data.length > 0) {
      data.forEach((account: any) => {
        if (account.children) {
          account.children.forEach((child: any) => {
            console.log(`科目 ${child.code} - ${child.name}: 余额 = ${child.balance}`)
          })
        }
      })
    }
    
    accountTree.value = data || []
    if (accountTree.value.length === 0) {
      ElMessage.warning('科目树为空，请先添加科目数据')
    }
  } catch (error: any) {
    const errorMessage = error?.response?.data?.message || error?.message || '加载科目列表失败'
    ElMessage.error(errorMessage)
    console.error('加载科目列表失败:', error)
    accountTree.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadAccounts()
})

// 当页面被激活时（从其他页面返回），重新加载数据
onActivated(() => {
  console.log('科目页面被激活，重新加载科目树')
  loadAccounts()
})

const formData = ref({
  code: '',
  name: '',
  type: '',
  parentId: '',
  currency: 'CNY'
})

const formRules: FormRules = {
  code: [{ required: true, message: '请输入科目编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入科目名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择科目类型', trigger: 'change' }],
  currency: [{ required: true, message: '请选择币种', trigger: 'change' }]
}

const formatNumber = (num: number) => {
  return num.toLocaleString('zh-CN')
}

const handleNodeClick = (data: Account) => {
  selectedAccount.value = data
  console.log('选中科目:', data)
}

const getParentName = (parentId: string | number | null | undefined) => {
  if (!parentId) return '-'
  
  // Find parent account name
  const findAccount = (accounts: Account[], id: string | number): Account | null => {
    for (const account of accounts) {
      if (account.id?.toString() === id.toString()) return account
      if (account.children) {
        const found = findAccount(account.children, id)
        if (found) return found
      }
    }
    return null
  }
  
  const parent = findAccount(accountTree.value, parentId)
  return parent ? `${parent.code} ${parent.name}` : '-'
}

const getTypeLabel = (type: string) => {
  const typeMap: Record<string, string> = {
    'asset': '资产类',
    'liability': '负债类',
    'equity': '权益类',
    'income': '收入类',
    'expense': '费用类'
  }
  return typeMap[type] || type
}

const handleAdd = () => {
  router.push('/gl/accounts/new')
}

const handleEdit = () => {
  if (!selectedAccount.value) return
  
  router.push(`/gl/accounts/${selectedAccount.value.id}/edit`)
}

const handleDelete = async () => {
  if (!selectedAccount.value) return
  
  try {
    await ElMessageBox.confirm('确定要删除这个科目吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteAccount(selectedAccount.value.id)
    ElMessage.success('删除成功')
    selectedAccount.value = null
    loadAccounts()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error('删除科目失败:', error)
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (dialogTitle.value === '新增科目') {
          await createAccount(formData.value)
          ElMessage.success('添加成功')
        } else if (selectedAccount.value) {
          await updateAccount(selectedAccount.value.id, formData.value)
          ElMessage.success('修改成功')
        }
        dialogVisible.value = false
        loadAccounts()
      } catch (error: any) {
        ElMessage.error(dialogTitle.value === '新增科目' ? '添加失败' : '修改失败')
        console.error('保存科目失败:', error)
      }
    }
  })
}

const transactionsDialogVisible = ref(false)
const transactions = ref<any[]>([])
const loadingTransactions = ref(false)
const selectedTransaction = ref<any>(null)

const showTransactions = async () => {
  if (!selectedAccount.value) return
  
  try {
    loadingTransactions.value = true
    transactionsDialogVisible.value = true
    
    console.log('=== 查询科目交易 ===')
    console.log('科目ID:', selectedAccount.value.id)
    console.log('科目编码:', selectedAccount.value.code)
    console.log('科目名称:', selectedAccount.value.name)
    
    const data = await getAccountTransactions(selectedAccount.value.id)
    
    console.log('返回的交易数量:', data?.length || 0)
    if (data && data.length > 0) {
      data.forEach((trans: any, index: number) => {
        console.log(`\n交易 ${index + 1}: ${trans.reference}`)
        console.log('  交易ID:', trans.id)
        console.log('  分录数量:', trans.items?.length || 0)
        if (trans.items) {
          trans.items.forEach((item: any, idx: number) => {
            console.log(`  分录 ${idx + 1}:`, {
              accountId: item.accountId,
              accountCode: item.accountCode,
              accountName: item.accountName,
              debit: item.debit,
              credit: item.credit,
              description: item.description
            })
          })
        }
      })
    }
    console.log('===================\n')
    
    transactions.value = data || []
  } catch (error: any) {
    ElMessage.error('加载交易记录失败')
    console.error('加载交易记录失败:', error)
  } finally {
    loadingTransactions.value = false
  }
}

const isCurrentAccount = (accountId: number | string) => {
  if (!selectedAccount.value) return false
  return String(accountId) === String(selectedAccount.value.id)
}

const handleMakeJournal = (transaction: any) => {
  if (!transaction || !transaction.id) {
    ElMessage.warning('请选择一条交易记录')
    return
  }
  
  transactionsDialogVisible.value = false
  
  // 跳转到做分录页面，传递交易ID以加载完整交易数据
  router.push({
    path: '/gl/journal-entry',
    query: { 
      transactionId: transaction.id.toString()
    }
  })
}
</script>

<style lang="scss" scoped>
.accounts-page {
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
  
  .content-layout {
    display: flex;
    gap: 24px;
    
    .left-panel {
      flex: 1;
      min-width: 0;
      
      .tree-node {
        flex: 1;
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding-right: 16px;
        
        .tree-node-content {
          display: flex;
          align-items: center;
          gap: 8px;
          
          .tree-node-code {
            font-family: monospace;
            font-size: 13px;
            color: #909399;
          }
          
          .tree-node-name {
            font-size: 14px;
            color: #606266;
          }
        }
        
        .tree-node-balance {
          font-size: 14px;
          font-weight: 500;
          color: #303133;
        }
      }
    }
    
    .right-panel {
      width: 400px;
      
      .account-detail {
        .detail-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          margin-bottom: 16px;
          
          h4 {
            margin: 0;
            font-size: 16px;
            font-weight: 600;
          }
          
          .detail-actions {
            display: flex;
            gap: 8px;
          }
        }
        
        .amount-value {
          font-size: 16px;
          font-weight: 600;
          color: #303133;
        }
        
        .detail-footer {
          margin-top: 16px;
          padding-top: 16px;
          border-top: 1px solid #e8e8e8;
        }
      }
    }
  }
}
</style>

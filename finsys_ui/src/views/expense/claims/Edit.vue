<template>
  <div class="claim-edit-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>编辑报销单</h3>
            <p class="subtitle">报销单编号: {{ claim.claimNo }}</p>
          </div>
          <div class="actions">
            <el-button @click="handleCancel">取消</el-button>
            <el-button type="primary" @click="handleSubmit">保存</el-button>
          </div>
        </div>
      </template>

      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="120px"
        style="max-width: 800px; margin: 0 auto;"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="报销单编号" prop="claimNo">
              <el-input v-model="form.claimNo" placeholder="系统自动生成" disabled />
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="员工编号" prop="employeeId">
              <el-input v-model="form.employeeId" placeholder="请输入员工编号" />
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="日期" prop="date">
              <el-date-picker
                v-model="form.date"
                type="date"
                placeholder="请选择日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="费用类型" prop="expenseType">
              <el-select v-model="form.expenseType" placeholder="请选择费用类型" style="width: 100%">
                <el-option label="差旅费" value="travel" />
                <el-option label="餐费" value="meal" />
                <el-option label="交通费" value="transportation" />
                <el-option label="办公用品" value="office_supply" />
                <el-option label="通讯费" value="communication" />
                <el-option label="培训费" value="training" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="金额" prop="amount">
              <el-input-number 
                v-model="form.amount" 
                placeholder="请输入金额"
                :min="0"
                :precision="2"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="草稿" value="draft" />
                <el-option label="待审批" value="pending" />
                <el-option label="已批准" value="approved" />
                <el-option label="已驳回" value="rejected" />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="24">
            <el-form-item label="说明" prop="description">
              <el-input 
                v-model="form.description" 
                type="textarea" 
                placeholder="请输入报销说明"
                :rows="4"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const formRef = ref()

// 模拟从API获取的报销单数据
const claim = ref({
  id: route.params.id,
  claimNo: 'CLM20230601001',
  employeeId: 'EMP001',
  date: '2023-06-01',
  expenseType: 'travel',
  amount: 1200.00,
  status: 'pending',
  description: '出差至上海参加会议产生的差旅费用'
})

const form = reactive({
  claimNo: 'CLM20230601001',
  employeeId: 'EMP001',
  date: '2023-06-01',
  expenseType: 'travel',
  amount: 1200.00,
  status: 'pending',
  description: '出差至上海参加会议产生的差旅费用'
})

const rules = {
  employeeId: [
    { required: true, message: '请输入员工编号', trigger: 'blur' }
  ],
  date: [
    { required: true, message: '请选择日期', trigger: 'change' }
  ],
  expenseType: [
    { required: true, message: '请选择费用类型', trigger: 'change' }
  ],
  amount: [
    { required: true, message: '请输入金额', trigger: 'blur' }
  ]
}

onMounted(() => {
  // 在实际应用中，这里应该通过API获取报销单详细信息
  // Object.assign(form, claim.value)
})

const handleCancel = () => {
  router.back()
}

const handleSubmit = () => {
  formRef.value.validate((valid: boolean) => {
    if (valid) {
      ElMessage.success('编辑报销单成功')
      router.push('/expense/claims')
    } else {
      ElMessage.error('请完善必填信息')
    }
  })
}
</script>

<style lang="scss" scoped>
.claim-edit-page {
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
    
    .actions {
      display: flex;
      gap: 12px;
    }
  }
}
</style>
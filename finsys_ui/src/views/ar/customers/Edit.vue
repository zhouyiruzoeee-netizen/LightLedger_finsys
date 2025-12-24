<template>
  <div class="customer-edit-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>编辑客户</h3>
            <p class="subtitle">客户编号: {{ customer.code }}</p>
          </div>
          <div class="actions">
            <el-button @click="handleCancel">取消</el-button>
            <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
          </div>
        </div>
      </template>

      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="120px"
        style="max-width: 600px; margin: 0 auto;"
        v-loading="loading"
      >
        <el-form-item label="客户名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入客户名称" />
        </el-form-item>
        
        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="form.contactPerson" placeholder="请输入联系人姓名" />
        </el-form-item>
        
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        
        <el-form-item label="电子邮箱" prop="contactEmail">
          <el-input v-model="form.contactEmail" placeholder="请输入电子邮箱" />
        </el-form-item>
        
        <el-form-item label="地址" prop="address">
          <el-input 
            v-model="form.address" 
            type="textarea" 
            placeholder="请输入详细地址"
            :rows="3"
          />
        </el-form-item>
        
        <el-form-item label="付款条款" prop="paymentTerms">
          <el-select v-model="form.paymentTerms" placeholder="请选择付款条款" style="width: 100%">
            <el-option label="月结30天" value="月结30天" />
            <el-option label="月结60天" value="月结60天" />
            <el-option label="季度结算" value="季度结算" />
            <el-option label="货到付款" value="货到付款" />
            <el-option label="预收50%" value="预收50%" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="备注" prop="remark">
          <el-input 
            v-model="form.remark" 
            type="textarea" 
            placeholder="请输入备注信息"
            :rows="3"
          />
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="active">启用</el-radio>
            <el-radio label="inactive">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCustomerById, updateCustomer } from '@/api/ar/customers'
import type { Customer } from '@/types'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const saving = ref(false)
const loading = ref(false)

const customer = ref<Customer | null>(null)

const form = reactive({
  name: '',
  contactPerson: '',
  contactPhone: '',
  contactEmail: '',
  address: '',
  paymentTerms: '',
  remark: '',
  status: 'active'
})

const rules = {
  name: [
    { required: true, message: '请输入客户名称', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ],
  contactEmail: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

onMounted(async () => {
  const customerId = route.params.id as string
  if (!customerId) {
    ElMessage.error('客户ID不存在')
    router.back()
    return
  }

  try {
    loading.value = true
    const found = await getCustomerById(customerId)
    
    if (!found) {
      ElMessage.error('客户不存在')
      router.back()
      return
    }

    customer.value = found
    Object.assign(form, {
      name: found.name || '',
      contactPerson: found.contactPerson || '',
      contactPhone: found.contactPhone || '',
      contactEmail: found.contactEmail || '',
      paymentTerms: found.paymentTerms || '',
      status: found.status || 'active'
    })
  } catch (error: any) {
    ElMessage.error('加载客户信息失败')
    console.error('加载客户信息失败:', error)
    router.back()
  } finally {
    loading.value = false
  }
})

const handleCancel = () => {
  router.back()
}

const handleSubmit = async () => {
  if (!formRef.value || !customer.value?.id) return
  
  try {
    await formRef.value.validate()
    saving.value = true
    
    await updateCustomer(customer.value.id, {
      name: form.name,
      contactPerson: form.contactPerson,
      contactPhone: form.contactPhone,
      contactEmail: form.contactEmail,
      paymentTerms: form.paymentTerms,
      status: form.status
    })
    
      ElMessage.success('编辑客户成功')
      router.push('/ar/customers')
  } catch (error: any) {
    if (error !== false) { // 表单验证失败时error为false
      ElMessage.error(error.message || '编辑客户失败')
      console.error('编辑客户失败:', error)
    }
  } finally {
    saving.value = false
  }
}
</script>

<style lang="scss" scoped>
.customer-edit-page {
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
<template>
  <div class="settings-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <h3>系统设置</h3>
            <p class="subtitle">管理企业基础信息和系统配置</p>
          </div>
          <el-button type="primary" @click="handleAddUser" v-if="activeTab === 'users'">
            添加员工
          </el-button>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" tab-position="left" style="min-height: 400px" @tab-change="handleTabChange">
        <el-tab-pane name="company">
          <template #label>
            <div class="tab-label">
              <el-icon><OfficeBuilding /></el-icon>
              <span>企业信息</span>
            </div>
          </template>
          
          <div class="tab-content" v-loading="loading">
            <h4>企业基本信息</h4>
            
            <el-form :model="companyForm" label-width="120px" style="max-width: 600px">
              <el-form-item label="企业名称">
                <el-input v-model="companyForm.name" />
              </el-form-item>
              
              <el-form-item label="统一社会信用代码">
                <el-input v-model="companyForm.taxId" />
              </el-form-item>
              
              <el-form-item label="企业规模">
                <el-select v-model="companyForm.scale" style="width: 100%">
                  <el-option label="小型企业（50人以下）" value="small" />
                  <el-option label="中型企业（50-200人）" value="medium" />
                  <el-option label="大型企业（200人以上）" value="large" />
                </el-select>
              </el-form-item>
              
              <el-form-item label="注册资金（万元）">
                <el-input-number v-model="companyForm.registeredCapital" :min="0" :step="100" />
              </el-form-item>
              
              <el-form-item label="法定代表人">
                <el-input v-model="companyForm.legalPerson" />
              </el-form-item>
              
              <el-form-item label="联系电话">
                <el-input v-model="companyForm.contactPhone" />
              </el-form-item>
              
              <el-form-item label="企业地址">
                <el-input
                  v-model="companyForm.address"
                  type="textarea"
                  :rows="3"
                />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" icon="Select" :loading="saving" @click="handleSaveCompany">保存更改</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
        
        <el-tab-pane name="users">
          <template #label>
            <div class="tab-label">
              <el-icon><User /></el-icon>
              <span>员工管理</span>
            </div>
          </template>
          
          <div class="tab-content" v-loading="loading">
            <h4>员工管理</h4>
            
            <el-table :data="users" style="width: 100%; margin-top: 16px" v-loading="loading">
              <el-table-column label="用户名" width="120" prop="username" />
              <el-table-column label="姓名" width="120" prop="name" />
              <el-table-column label="邮箱" min-width="180" prop="email" />
              <el-table-column label="角色" width="120" prop="role" />
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.status === 'active' ? 'success' : 'info'">
                    {{ row.status === 'active' ? '启用' : '停用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="最后登录" width="180">
                <template #default="{ row }">
                  {{ formatDate(row.lastLogin) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180">
                <template #default="{ row }">
                  <el-button link type="primary" icon="Edit" @click="handleEditUser(row)">编辑</el-button>
                  <el-button link type="danger" icon="Delete" @click="handleDeleteUser(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 员工表单弹窗 -->
    <el-dialog
      v-model="userDialogVisible"
      :title="isEditUser ? '编辑员工' : '添加员工'"
      width="600px"
    >
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="userFormRules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" :disabled="isEditUser" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="userForm.name" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" style="width: 100%">
            <el-option label="会计" value="ACCOUNTANT" />
            <el-option label="财务经理" value="MANAGER" />
            <el-option label="销售" value="SALES" />
            <el-option label="采购" value="PURCHASE" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="userForm.status" style="width: 100%">
            <el-option label="启用" value="active" />
            <el-option label="停用" value="inactive" />
          </el-select>
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEditUser">
          <el-input v-model="userForm.password" type="password" show-password placeholder="不填则默认为123456" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword" v-if="isEditUser">
          <el-input v-model="userForm.newPassword" type="password" show-password placeholder="不填则不修改密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSaveUser">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import type { User, Company } from '@/types'
import { getCompanyInfo, updateCompanyInfo, getUserList, createUser, updateUser, deleteUser } from '@/api/settings'

const activeTab = ref('company')
const userFormRef = ref<FormInstance>()

const companyForm = ref<Company>({
  name: '',
  taxId: '',
  scale: 'small',
  registeredCapital: 0,
  legalPerson: '',
  contactPhone: '',
  address: ''
})

const users = ref<User[]>([])
const loading = ref(false)
const saving = ref(false)

// 员工表单
const userDialogVisible = ref(false)
const isEditUser = ref(false)
const userForm = ref<Partial<User>>({
  username: '',
  name: '',
  email: '',
  role: 'ACCOUNTANT',
  status: 'active',
  password: '',
  newPassword: ''
})

// 表单验证规则
const userFormRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ],
  password: [
    { required: false, message: '请输入密码', trigger: 'blur' }
  ]
}

// 加载企业信息
const loadCompanyInfo = async () => {
  try {
    loading.value = true
    const data = await getCompanyInfo()
    if (data) {
      companyForm.value = {
        name: data.data.name || '',
        taxId: data.data.taxId || '',
        scale: data.data.scale || 'small',
        registeredCapital: data.data.registeredCapital || 0,
        legalPerson: data.data.legalPerson || '',
        contactPhone: data.data.contactPhone || '',
        address: data.data.address || ''
      }
    }
  } catch (error: any) {
    ElMessage.error('加载企业信息失败')
    console.error('加载企业信息失败:', error)
  } finally {
    loading.value = false
  }
}

// 保存企业信息
const handleSaveCompany = async () => {
  try {
    saving.value = true
    await updateCompanyInfo(companyForm.value)
    ElMessage.success('保存成功')
  } catch (error: any) {
    ElMessage.error(error.message || '保存失败')
    console.error('保存企业信息失败:', error)
  } finally {
    saving.value = false
  }
}

// 加载员工列表
const loadUsers = async () => {
  try {
    loading.value = true
    const data = await getUserList()
    users.value = data || []
  } catch (error: any) {
    ElMessage.error('加载员工列表失败')
    console.error('加载员工列表失败:', error)
    users.value = []
  } finally {
    loading.value = false
  }
}

// 添加员工
const handleAddUser = () => {
  isEditUser.value = false
  userForm.value = {
    username: '',
    name: '',
    email: '',
    role: 'ACCOUNTANT',
    status: 'active',
    password: '',
    newPassword: ''
  }
  userDialogVisible.value = true
}

// 编辑员工
const handleEditUser = (user: User) => {
  isEditUser.value = true
  userForm.value = {
    id: user.id,
    username: user.username,
    name: user.name,
    email: user.email,
    role: user.role,
    status: user.status,
    password: '',
    newPassword: ''
  }
  userDialogVisible.value = true
}

// 删除员工
const handleDeleteUser = async (user: User) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除员工 "${user.name}" 吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await deleteUser(user.id!)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
      console.error('删除员工失败:', error)
    }
  }
}

// 保存员工
const handleSaveUser = async () => {
  if (!userFormRef.value) return

  try {
    await userFormRef.value.validate()
    saving.value = true

    if (isEditUser.value) {
      // 编辑模式
      const updateData: Partial<User> = {
        name: userForm.value.name,
        email: userForm.value.email,
        role: userForm.value.role,
        status: userForm.value.status
      }
      // 如果提供了新密码，则更新密码
      if (userForm.value.newPassword && userForm.value.newPassword.trim() !== '') {
        updateData.password = userForm.value.newPassword
      }
      await updateUser(userForm.value.id!, updateData)
      ElMessage.success('更新成功')
    } else {
      // 新增模式
      const createData: Partial<User> = {
        username: userForm.value.username,
        name: userForm.value.name,
        email: userForm.value.email,
        role: userForm.value.role,
        status: userForm.value.status,
        password: userForm.value.password || '123456' // 默认密码
      }
      await createUser(createData)
      ElMessage.success('添加成功')
    }

    userDialogVisible.value = false
    loadUsers()
  } catch (error: any) {
    if (error !== false) { // 表单验证失败时error为false
      ElMessage.error(error.message || '保存失败')
      console.error('保存员工失败:', error)
    }
  } finally {
    saving.value = false
  }
}

// 格式化日期
const formatDate = (date: string | Date | null | undefined) => {
  if (!date) return '-'
  const d = typeof date === 'string' ? new Date(date) : date
  return d.toLocaleString('zh-CN', { 
    year: 'numeric', 
    month: '2-digit', 
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 监听标签页切换
const handleTabChange = (tabName: string) => {
  if (tabName === 'company') {
    loadCompanyInfo()
  } else if (tabName === 'users') {
    loadUsers()
  }
}

onMounted(() => {
  loadCompanyInfo()
})
</script>

<style lang="scss" scoped>
.settings-page {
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
  
  .tab-label {
    display: flex;
    align-items: center;
    gap: 8px;
  }
  
  .tab-content {
    padding: 0 24px;
    
    h4 {
      margin: 0 0 16px;
      font-size: 16px;
      font-weight: 600;
    }
  }
}
</style>

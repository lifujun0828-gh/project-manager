<template>
  <div class="profile-page">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card shadow="hover" class="avatar-card">
          <div class="avatar-section">
            <el-avatar :size="96" :src="form.avatar" class="avatar-img">
              <span style="font-size:36px">{{ (form.realName || form.username || 'U')[0] }}</span>
            </el-avatar>
            <h3 class="avatar-name">{{ form.realName || form.username }}</h3>
            <p class="avatar-role">
              <el-tag v-for="r in displayRoles" :key="r" size="small" style="margin:0 2px">{{ r }}</el-tag>
            </p>
            <el-divider />
            <el-descriptions :column="1" size="small" class="quick-info">
              <el-descriptions-item label="用户名">{{ form.username }}</el-descriptions-item>
              <el-descriptions-item label="邮箱">{{ form.email || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="手机">{{ form.phone || '未设置' }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card shadow="hover" class="form-card">
          <template #header>
            <div class="card-header"><el-icon><UserFilled /></el-icon><span>基本信息</span></div>
          </template>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" label-position="right">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="用户名">
                  <el-input v-model="form.username" disabled />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="姓名" prop="realName">
                  <el-input v-model="form.realName" placeholder="请输入姓名" maxlength="20" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="form.email" placeholder="请输入邮箱" maxlength="50">
                    <template #prefix><el-icon><Message /></el-icon></template>
                  </el-input>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11">
                    <template #prefix><el-icon><Phone /></el-icon></template>
                  </el-input>
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio-button :value="1">男</el-radio-button>
                <el-radio-button :value="0">女</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="handleSubmit" :icon="Check">保存修改</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled, Message, Phone, Check } from '@element-plus/icons-vue'
import { updateProfile } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  username: '', realName: '', email: '', phone: '', gender: 1, avatar: ''
})

const rules = {
  email: [{ type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }],
  phone: [{ pattern: /^1\d{10}$/, message: '请输入正确的手机号', trigger: 'blur' }]
}

const displayRoles = computed(() => {
  const map = { 'ROLE_super_admin': '超级管理员' }
  return (userStore.roles || []).map(r => map[r] || r).filter(Boolean).slice(0, 5)
})

const savedData = reactive({})

onMounted(() => {
  const info = userStore.userInfo || {}
  form.username = info.username || ''
  form.realName = info.realName || ''
  form.email = info.email || ''
  form.phone = info.phone || ''
  form.gender = info.gender ?? 1
  form.avatar = info.avatar || ''
  Object.assign(savedData, { ...form })
})

function resetForm() {
  Object.assign(form, { ...savedData })
}

async function handleSubmit() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const res = await updateProfile({ realName: form.realName, email: form.email, phone: form.phone, gender: form.gender })
    if (res.code === 200) {
      ElMessage.success('保存成功')
      userStore.userInfo = { ...userStore.userInfo, realName: form.realName, email: form.email, phone: form.phone, gender: form.gender }
      Object.assign(savedData, { ...form })
    }
  } finally { submitting.value = false }
}
</script>

<style scoped>
.profile-page { padding: 0; min-height: 100%; }
.avatar-card { text-align: center; }
.avatar-section { padding: 10px 0; }
.avatar-img { margin-bottom: 12px; background: linear-gradient(135deg, #1890ff, #36a3f7); color: #fff; }
.avatar-name { font-size: 18px; margin: 8px 0 4px; color: #303133; }
.avatar-role { margin: 4px 0; }
.quick-info { margin-top: 8px; }
.form-card { min-height: 300px; }
.card-header { display: flex; align-items: center; gap: 8px; font-size: 15px; font-weight: 600; color: #303133; }
</style>

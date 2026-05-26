<template>
  <div class="password-page">
    <div class="pwd-wrapper">
      <el-card shadow="hover" class="pwd-card">
        <template #header>
          <div class="card-header"><el-icon><Lock /></el-icon><span>修改密码</span></div>
        </template>
          <el-alert
            title="密码长度至少6位，建议使用字母、数字和特殊字符组合"
            type="info"
            :closable="false"
            show-icon
            style="margin-bottom:20px"
          />
          <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" label-position="right" size="default">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="form.oldPassword" type="password" show-password placeholder="请输入原密码">
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="form.newPassword" type="password" show-password placeholder="请输入新密码">
                <template #prefix><el-icon><Key /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" show-password placeholder="请再次输入新密码">
                <template #prefix><el-icon><Key /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="handleSubmit" :icon="Check">确认修改</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, Key, Check } from '@element-plus/icons-vue'
import { updatePassword } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const validatePass = (rule, value, callback) => {
  if (value !== form.newPassword) callback(new Error('两次输入的新密码不一致'))
  else callback()
}

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validatePass, trigger: 'blur' }
  ]
}

function resetForm() {
  form.oldPassword = ''; form.newPassword = ''; form.confirmPassword = ''
  formRef.value?.resetFields()
}

async function handleSubmit() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const res = await updatePassword({ oldPassword: form.oldPassword, newPassword: form.newPassword })
    if (res.code === 200) {
      ElMessage.success('密码修改成功，即将跳转登录页')
      setTimeout(() => { userStore.logout().then(() => router.push('/login')) }, 1500)
    }
  } finally { submitting.value = false }
}
</script>

<style scoped>
.password-page { padding: 0; }
.pwd-wrapper { max-width: 500px; margin: 0 auto; }
.pwd-card { }
.card-header { display: flex; align-items: center; gap: 8px; font-size: 15px; font-weight: 600; color: #303133; }
</style>

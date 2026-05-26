<template>
  <div class="login-wrapper">
    <div class="login-left">
      <div class="brand-area">
        <div class="brand-logo">
          <div class="logo-icon">HT</div>
        </div>
        <h1 class="brand-name">唐山海泰新能科技股份有限公司</h1>
        <p class="brand-desc">Haitai New Energy Technology Co., Ltd.</p>
        <div class="brand-features">
          <div class="feature-item">
            <el-icon :size="20"><Check /></el-icon>
            <span>项目全生命周期管理</span>
          </div>
          <div class="feature-item">
            <el-icon :size="20"><Check /></el-icon>
            <span>智能化进度追踪与预警</span>
          </div>
          <div class="feature-item">
            <el-icon :size="20"><Check /></el-icon>
            <span>多角色协同审批流程</span>
          </div>
          <div class="feature-item">
            <el-icon :size="20"><Check /></el-icon>
            <span>数据可视化决策支持</span>
          </div>
        </div>
      </div>
    </div>
    <div class="login-right">
      <div class="login-card">
        <div class="login-header">
          <h2>欢迎登录</h2>
          <p>工程项目管理系统</p>
        </div>
        <el-form ref="formRef" :model="loginForm" :rules="rules" size="large">
          <el-form-item prop="username">
            <el-input v-model="loginForm.username" placeholder="请输入用户名" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
          </el-form-item>
          <el-form-item prop="captchaAnswer">
            <el-row :gutter="10" style="width:100%">
              <el-col :span="14">
                <el-input v-model="loginForm.captchaAnswer" placeholder="验证码" :prefix-icon="Key" />
              </el-col>
              <el-col :span="10">
                <div class="captcha-box" @click="refreshCaptcha">
                  <span v-if="captchaLoading">加载中...</span>
                  <span v-else class="captcha-text">{{ captchaQuestion }}</span>
                </div>
              </el-col>
            </el-row>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" class="login-btn" @click="handleLogin" round>
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>
      </div>
      <p class="login-copyright">Copyright &copy; 2026 唐山海泰新能科技股份有限公司 版权所有</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Key, Check } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getCaptcha } from '@/api/auth'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const captchaQuestion = ref('')
const captchaLoading = ref(false)
const captchaId = ref('')

const loginForm = reactive({ username: '', password: '', captchaAnswer: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captchaAnswer: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

async function refreshCaptcha() {
  captchaLoading.value = true
  try {
    const res = await getCaptcha()
    if (res.code === 200 && res.data) { captchaId.value = res.data.captchaId; captchaQuestion.value = res.data.question }
  } catch { captchaQuestion.value = '点击刷新' } finally { captchaLoading.value = false }
}

async function handleLogin() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }
  loading.value = true
  try {
    await userStore.login({ username: loginForm.username, password: loginForm.password, captchaId: captchaId.value, captchaAnswer: loginForm.captchaAnswer })
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/dashboard')
  } catch { refreshCaptcha() } finally { loading.value = false }
}

onMounted(() => { refreshCaptcha() })
</script>

<style scoped>
.login-wrapper {
  display: flex;
  height: 100vh;
  overflow: hidden;
}
.login-left {
  flex: 1;
  background: linear-gradient(135deg, #0a2540 0%, #1a3a5c 40%, #1890ff 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}
.login-left::before {
  content: '';
  position: absolute;
  width: 600px;
  height: 600px;
  border-radius: 50%;
  background: rgba(255,255,255,0.03);
  top: -150px;
  right: -150px;
}
.login-left::after {
  content: '';
  position: absolute;
  width: 400px;
  height: 400px;
  border-radius: 50%;
  background: rgba(255,255,255,0.03);
  bottom: -100px;
  left: -100px;
}
.brand-area {
  text-align: center;
  color: #fff;
  padding: 40px;
  position: relative;
  z-index: 1;
}
.brand-logo { margin-bottom: 28px; }
.logo-icon {
  display: inline-block;
  width: 90px;
  height: 90px;
  line-height: 90px;
  font-size: 32px;
  font-weight: 800;
  color: #fff;
  background: rgba(255,255,255,0.15);
  border: 3px solid rgba(255,255,255,0.3);
  border-radius: 20px;
  letter-spacing: 2px;
}
.brand-name {
  font-size: 22px;
  font-weight: 600;
  margin: 0 0 8px;
  letter-spacing: 2px;
}
.brand-desc {
  font-size: 13px;
  opacity: 0.7;
  margin: 0 0 40px;
  letter-spacing: 1px;
}
.brand-features { text-align: left; display: inline-block; }
.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  font-size: 14px;
  opacity: 0.85;
}
.login-right {
  width: 460px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: 40px;
}
.login-card {
  width: 100%;
  max-width: 380px;
}
.login-header {
  text-align: center;
  margin-bottom: 36px;
}
.login-header h2 {
  font-size: 26px;
  color: #303133;
  margin: 0 0 8px;
  font-weight: 600;
}
.login-header p {
  font-size: 14px;
  color: #909399;
  margin: 0;
}
.login-btn { width: 100%; height: 44px; font-size: 16px; letter-spacing: 4px; }
.login-copyright {
  color: #c0c4cc;
  font-size: 12px;
  margin-top: 30px;
  text-align: center;
  white-space: nowrap;
}
.captcha-box {
  height: 40px;
  line-height: 40px;
  background: #f5f7fa;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  text-align: center;
  cursor: pointer;
  user-select: none;
}
.captcha-box:hover { border-color: #1890ff; background: #ecf5ff; }
.captcha-text { font-size: 17px; font-weight: bold; color: #1890ff; letter-spacing: 2px; }
</style>

<template>
  <div class="page-404">
    <div class="error-content">
      <h1 class="error-code">404</h1>
      <p class="error-message">页面未找到</p>
      <p class="error-desc">您访问的页面不存在或已被移除</p>
      <el-button type="primary" @click="$router.push('/dashboard')">返回首页</el-button>
    </div>
  </div>
</template>

<script setup>
</script>

<style scoped>
.page-404 {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  background: #f0f2f5;
}
.error-content {
  text-align: center;
}
.error-code {
  font-size: 120px;
  font-weight: 700;
  color: #1890ff;
  margin: 0;
  line-height: 1.2;
}
.error-message {
  font-size: 24px;
  color: #303133;
  margin: 16px 0;
}
.error-desc {
  font-size: 14px;
  color: #909399;
  margin-bottom: 24px;
}
</style>

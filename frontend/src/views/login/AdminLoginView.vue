<template>
  <div class="login-container admin-login">
    <el-card class="login-card">
      <template #header>
        <h2 class="login-title">🔐 Quest-Cert 管理员入口</h2>
        <p class="login-subtitle">此入口仅限超级管理员使用</p>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="管理员用户名" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" size="large" show-password @keyup.enter="handleLogin" />
        </el-form-item>
        <el-form-item prop="secretKey">
          <el-input v-model="form.secretKey" type="password" placeholder="管理员密钥" prefix-icon="Key" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">管理员登录</el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="text" @click="$router.push('/login')">← 返回普通登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
  import { reactive, ref } from 'vue'
  import type { FormInstance, FormRules } from 'element-plus'
  import { ElMessage } from 'element-plus'
  import { useRouter } from 'vue-router'
  import { useUserStore } from '@/stores/user'
  import { adminLoginApi } from '@/api/auth'

  const router = useRouter()
  const userStore = useUserStore()
  const formRef = ref<FormInstance>()
  const loading = ref(false)

  const form = reactive({ username: '', password: '', secretKey: '' })
  const rules: FormRules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
    secretKey: [{ required: true, message: '请输入管理员密钥', trigger: 'blur' }],
  }

  async function handleLogin() {
    if (!formRef.value) return
    await formRef.value.validate(async (valid) => {
      if (!valid) return
      loading.value = true
      try {
        const res: any = await adminLoginApi(form)
        userStore.setToken(res.data.token)
        userStore.setUserInfo(res.data.userInfo)
        ElMessage.success('登录成功')
        router.push('/')
      } catch {} finally { loading.value = false }
    })
  }
</script>

<style scoped>
  .login-container { height: 100vh; display: flex; align-items: center; justify-content: center; }
  .admin-login { background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%); }
  .login-card { width: 420px; }
  .login-title { text-align: center; margin: 0; font-size: 20px; color: #303133; }
  .login-subtitle { text-align: center; margin: 4px 0 0 0; font-size: 12px; color: #909399; }
  .login-btn { width: 100%; }
</style>

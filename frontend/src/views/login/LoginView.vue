<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <h2 class="login-title">Quest-Cert 认证考试系统</h2>
      </template>

      <!-- 登录表单 -->
      <el-form v-if="mode === 'login'" ref="loginFormRef" :model="loginForm" :rules="loginRules" label-width="0">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" size="large" show-password @keyup.enter="handleLogin" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">登 录</el-button>
        </el-form-item>
        <div class="form-footer">
          <el-button type="text" @click="mode = 'register'">没有账号？立即注册</el-button>
        </div>
      </el-form>

      <!-- 注册表单 -->
      <el-form v-else ref="regFormRef" :model="regForm" :rules="regRules" label-width="0">
        <el-form-item prop="username">
          <el-input v-model="regForm.username" placeholder="设置用户名（3-50位）" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="regForm.password" type="password" placeholder="设置密码（至少6位）" prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input v-model="regForm.confirmPassword" type="password" placeholder="确认密码" prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <el-input v-model="regForm.nickname" placeholder="昵称（选填）" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="regForm.phone" placeholder="手机号（选填）" size="large" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleRegister">注 册</el-button>
        </el-form-item>
        <div class="form-footer">
          <el-button type="text" @click="mode = 'login'">已有账号？返回登录</el-button>
        </div>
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
  import { registerApi } from '@/api/auth'

  const router = useRouter()
  const userStore = useUserStore()
  const loginFormRef = ref<FormInstance>()
  const regFormRef = ref<FormInstance>()
  const loading = ref(false)
  const mode = ref<'login' | 'register'>('login')

  const loginForm = reactive({ username: '', password: '' })
  const loginRules: FormRules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  }

  const regForm = reactive({ username: '', password: '', confirmPassword: '', nickname: '', phone: '' })
  const regRules: FormRules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }, { min: 3, max: 50, message: '3-50个字符', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '至少6个字符', trigger: 'blur' }],
    confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' }, {
      validator: (_r: any, v: string, cb: any) => { v === regForm.password ? cb() : cb(new Error('两次密码不一致')) },
      trigger: 'blur'
    }],
  }

  async function handleLogin() {
    if (!loginFormRef.value) return
    await loginFormRef.value.validate(async (valid) => {
      if (!valid) return
      loading.value = true
      try {
        await userStore.login(loginForm)
        ElMessage.success('登录成功')
        router.push('/')
      } catch {} finally { loading.value = false }
    })
  }

  async function handleRegister() {
    if (!regFormRef.value) return
    await regFormRef.value.validate(async (valid) => {
      if (!valid) return
      loading.value = true
      try {
        await registerApi({ username: regForm.username, password: regForm.password, nickname: regForm.nickname, phone: regForm.phone })
        ElMessage.success('注册成功，请登录')
        mode.value = 'login'
        loginForm.username = regForm.username
      } catch {} finally { loading.value = false }
    })
  }
</script>

<style scoped>
  .login-container { height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
  .login-card { width: 420px; }
  .login-title { text-align: center; margin: 0; font-size: 20px; color: #303133; }
  .login-btn { width: 100%; }
  .form-footer { text-align: center; }
</style>

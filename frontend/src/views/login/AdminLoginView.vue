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
        <!-- 图形验证码：仅当该 IP 触发验证码要求时展示 -->
        <el-form-item v-if="captchaRequired" prop="captchaCode">
          <div class="captcha-row">
            <el-input v-model="form.captchaCode" placeholder="请输入验证码" prefix-icon="Picture" size="large" @keyup.enter="handleLogin" />
            <img v-if="captchaImage" :src="captchaImage" class="captcha-img" title="点击刷新验证码" alt="验证码" @click="loadCaptcha" />
            <div v-else class="captcha-img captcha-fallback" title="点击重新获取验证码" @click="loadCaptcha">点击获取</div>
          </div>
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
  import { computed, onMounted, reactive, ref } from 'vue'
  import type { FormInstance, FormRules } from 'element-plus'
  import { ElMessage } from 'element-plus'
  import { useRouter } from 'vue-router'
  import { useUserStore } from '@/stores/user'
  import { adminLoginApi, getCaptchaApi, captchaRequiredApi } from '@/api/auth'
  import type { CaptchaResult } from '@/api/auth'

  const router = useRouter()
  const userStore = useUserStore()
  const formRef = ref<FormInstance>()
  const loading = ref(false)

  const captchaRequired = ref(false)
  const captchaImage = ref('')

  const form = reactive({ username: '', password: '', secretKey: '', captchaId: '', captchaCode: '' })
  // 验证码校验规则随 captchaRequired 联动
  const rules = computed<FormRules>(() => ({
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
    secretKey: [{ required: true, message: '请输入管理员密钥', trigger: 'blur' }],
    captchaCode: captchaRequired.value
      ? [{ required: true, message: '请输入验证码', trigger: 'blur' }]
      : [],
  }))

  async function loadCaptcha() {
    try {
      const res = await getCaptchaApi()
      const data = res.data as CaptchaResult
      form.captchaId = data.captchaId
      captchaImage.value = data.imageBase64
      form.captchaCode = ''
    } catch {
      captchaImage.value = ''
      ElMessage.error('验证码加载失败，请点击图片区域重试')
    }
  }

  async function refreshCaptchaState() {
    try {
      const res = await captchaRequiredApi()
      captchaRequired.value = !!(res.data as { required?: boolean })?.required
      if (captchaRequired.value) await loadCaptcha()
    } catch {}
  }

  onMounted(refreshCaptchaState)

  async function handleLogin() {
    if (!formRef.value) return
    await formRef.value.validate(async (valid) => {
      if (!valid) return
      loading.value = true
      try {
        const res = await adminLoginApi({
          username: form.username,
          password: form.password,
          secretKey: form.secretKey,
          captchaId: form.captchaId || undefined,
          captchaCode: form.captchaCode || undefined,
        })
        const data = res.data as { token: string; userInfo: any }
        userStore.setToken(data.token)
        userStore.setUserInfo(data.userInfo)
        ElMessage.success('登录成功')
        router.push('/')
      } catch {
        await refreshCaptchaState()
      } finally { loading.value = false }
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
  .captcha-row { display: flex; gap: 8px; width: 100%; align-items: center; }
  .captcha-img { height: 40px; width: 120px; border: 1px solid #dcdfe6; border-radius: 4px; cursor: pointer; object-fit: contain; }
  .captcha-fallback { display: flex; align-items: center; justify-content: center; font-size: 13px; color: #909399; background: #f5f7fa; flex: 0 0 120px; }
</style>

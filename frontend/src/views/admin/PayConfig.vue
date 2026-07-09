<template>
  <div class="pay-config">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>支付配置</span>
          <el-tag :type="anyEnabled ? 'success' : 'info'" size="small">
            微信: {{ status.wechatEnabled ? '已生效' : '未生效' }} / 支付宝: {{ status.alipayEnabled ? '已生效' : '未生效' }}
          </el-tag>
        </div>
      </template>

      <el-alert
        title="配置保存后立即生效，无需重启。密钥类字段出于安全考虑以 ******** 脱敏显示；如需保留原值请勿改动该字段，重新填写才会覆盖。仅超级管理员可操作。"
        type="info"
        :closable="false"
        style="margin-bottom: 16px"
      />

      <el-tabs v-model="activeTab">
        <!-- 微信支付 -->
        <el-tab-pane label="微信支付" name="wechat">
          <el-form :model="wechat" label-width="150px" style="max-width: 720px" v-loading="wxLoading">
            <el-form-item label="启用微信支付">
              <el-switch v-model="wechat.enabled" />
            </el-form-item>
            <el-form-item label="AppID">
              <el-input v-model="wechat.wxAppId" placeholder="公众号/小程序 AppID" />
            </el-form-item>
            <el-form-item label="商户号 MchID">
              <el-input v-model="wechat.wxMchId" placeholder="微信支付商户号" />
            </el-form-item>
            <el-form-item label="APIv3 密钥">
              <el-input v-model="wechat.wxApiV3Key" type="password" show-password placeholder="APIv3 密钥" />
            </el-form-item>
            <el-form-item label="证书序列号">
              <el-input v-model="wechat.wxSerialNumber" placeholder="商户 API 证书序列号" />
            </el-form-item>
            <el-form-item label="商户私钥(PEM)">
              <el-input v-model="wechat.wxPrivateKey" type="textarea" :rows="4" placeholder="-----BEGIN PRIVATE KEY-----" />
            </el-form-item>
            <el-form-item label="回调通知地址">
              <el-input v-model="wechat.notifyUrl" placeholder="https://你的域名/api/payment/notify/wechat" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="wxSaving" @click="saveWechat">保存并生效</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 支付宝 -->
        <el-tab-pane label="支付宝" name="alipay">
          <el-form :model="alipay" label-width="150px" style="max-width: 720px" v-loading="aliLoading">
            <el-form-item label="启用支付宝">
              <el-switch v-model="alipay.enabled" />
            </el-form-item>
            <el-form-item label="AppID">
              <el-input v-model="alipay.aliAppId" placeholder="支付宝应用 AppID" />
            </el-form-item>
            <el-form-item label="应用私钥(PEM)">
              <el-input v-model="alipay.aliPrivateKey" type="textarea" :rows="4" placeholder="应用私钥" />
            </el-form-item>
            <el-form-item label="支付宝公钥(PEM)">
              <el-input v-model="alipay.aliPublicKey" type="textarea" :rows="4" placeholder="支付宝公钥" />
            </el-form-item>
            <el-form-item label="网关地址">
              <el-input v-model="alipay.aliGateway" placeholder="https://openapi.alipay.com/gateway.do" />
            </el-form-item>
            <el-form-item label="回调通知地址">
              <el-input v-model="alipay.notifyUrl" placeholder="https://你的域名/api/payment/notify/alipay" />
            </el-form-item>
            <el-form-item label="同步跳转地址">
              <el-input v-model="alipay.returnUrl" placeholder="支付完成后浏览器跳转地址" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="aliSaving" @click="saveAlipay">保存并生效</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getWechatConfig, getAlipayConfig, saveWechatConfig, saveAlipayConfig, getPayConfigStatus,
  type WechatPayConfig, type AlipayConfig,
} from '@/api/payment'

const activeTab = ref('wechat')
const wxLoading = ref(false)
const aliLoading = ref(false)
const wxSaving = ref(false)
const aliSaving = ref(false)

const wechat = reactive<WechatPayConfig>({ enabled: false })
const alipay = reactive<AlipayConfig>({ enabled: false })
const status = reactive({ wechatEnabled: false, alipayEnabled: false })

const anyEnabled = computed(() => status.wechatEnabled || status.alipayEnabled)

async function loadWechat() {
  wxLoading.value = true
  try {
    const { data } = await getWechatConfig()
    Object.assign(wechat, { enabled: false, wxAppId: '', wxMchId: '', wxApiV3Key: '', wxSerialNumber: '', wxPrivateKey: '', notifyUrl: '' }, data)
  } finally { wxLoading.value = false }
}
async function loadAlipay() {
  aliLoading.value = true
  try {
    const { data } = await getAlipayConfig()
    Object.assign(alipay, { enabled: false, aliAppId: '', aliPrivateKey: '', aliPublicKey: '', aliGateway: '', notifyUrl: '', returnUrl: '' }, data)
  } finally { aliLoading.value = false }
}
async function loadStatus() {
  const { data } = await getPayConfigStatus()
  Object.assign(status, data)
}

async function saveWechat() {
  wxSaving.value = true
  try {
    await saveWechatConfig({ ...wechat })
    ElMessage.success('微信支付配置已保存并生效')
    await Promise.all([loadWechat(), loadStatus()])
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.message || '保存失败')
  } finally { wxSaving.value = false }
}
async function saveAlipay() {
  aliSaving.value = true
  try {
    await saveAlipayConfig({ ...alipay })
    ElMessage.success('支付宝配置已保存并生效')
    await Promise.all([loadAlipay(), loadStatus()])
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.message || '保存失败')
  } finally { aliSaving.value = false }
}

onMounted(() => {
  loadWechat()
  loadAlipay()
  loadStatus()
})
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>

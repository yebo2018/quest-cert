<template>
  <el-card>
    <template #header><span>我的钱包</span></template>
    <div class="wallet-info">
      <el-statistic title="账户余额（元）" :value="Number(balance)" :precision="2" />
    </div>
    <el-divider />
    <h4>充值</h4>
    <el-form label-width="100px">
      <el-form-item label="充值金额">
        <el-input-number v-model="rechargeAmount" :min="1" :max="10000" :precision="2" />
        <div class="quick-amount">
          <el-button v-for="a in [10, 50, 100, 500]" :key="a" size="small" @click="rechargeAmount = a">¥{{ a }}</el-button>
        </div>
      </el-form-item>
      <el-form-item label="支付方式">
        <el-radio-group v-model="payChannel">
          <el-radio value="BALANCE">模拟充值（测试）</el-radio>
          <el-radio value="WECHAT" :disabled="!channels.WECHAT">
            <el-icon><img src="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%2307C160'%3E%3Cpath d='M9.5 4C5.36 4 2 6.69 2 10c0 1.89 1.08 3.56 2.78 4.66L4 17l2.5-1.5c.72.2 1.48.3 2.25.35-.14-.45-.25-.92-.25-1.41 0-2.96 2.82-5.44 6.5-5.44.39 0 .76.03 1.13.08C15.44 5.86 12.72 4 9.5 4zm8 5.5c-3.31 0-6 2.12-6 4.75S14.19 19 17.5 19c.72 0 1.41-.1 2.06-.27L21.5 20l-.5-2c1.22-.87 2-2.13 2-3.5 0-2.63-2.69-4.75-6-4.75z'/%3E%3C/svg%3E" style="width:14px;height:14px;vertical-align:middle" /></el-icon>
            微信支付{{ channels.WECHAT ? '' : '（未开通）' }}
          </el-radio>
          <el-radio value="ALIPAY" :disabled="!channels.ALIPAY">
            <el-icon><img src="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%231677FF'%3E%3Cpath d='M21.422 15.358c-3.217-1.235-5.028-1.96-5.467-2.139-.307.646-.905 1.573-1.795 2.781 2.53 1.138 4.15 1.945 4.86 2.42.71.474 1.14.79 1.29.95.38-.89.72-1.88 1.01-2.96-.18-.15-.45-.47-.9-1.05zM12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2z'/%3E%3C/svg%3E" style="width:14px;height:14px;vertical-align:middle" /></el-icon>
            支付宝{{ channels.ALIPAY ? '' : '（未开通）' }}
          </el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleRecharge" :loading="loading">立即充值</el-button>
      </el-form-item>
    </el-form>

    <!-- 微信支付二维码弹窗 -->
    <el-dialog v-model="qrVisible" title="微信扫码支付" width="350px" :close-on-click-modal="false">
      <div class="qr-container">
        <p>请使用微信扫描下方二维码完成支付</p>
        <div class="qr-code">{{ payUrl }}</div>
        <p class="qr-amount">支付金额：¥{{ rechargeAmount }}</p>
        <el-button type="primary" @click="checkPayStatus">我已支付</el-button>
      </div>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { ElMessage } from 'element-plus'
  import { getWallet, rechargeWallet, getPayChannels, queryOrderStatus } from '@/api/payment'

  const balance = ref(0)
  const rechargeAmount = ref(100)
  const payChannel = ref<'BALANCE' | 'WECHAT' | 'ALIPAY'>('BALANCE')
  const loading = ref(false)
  const channels = ref<Record<string, boolean>>({ BALANCE: true, WECHAT: false, ALIPAY: false })
  const qrVisible = ref(false)
  const payUrl = ref('')
  const currentOrderNo = ref('')

  async function loadWallet() { const r: any = await getWallet(); balance.value = r.data.balance }
  async function loadChannels() { const r: any = await getPayChannels(); channels.value = r.data }

  async function handleRecharge() {
    loading.value = true
    try {
      const res: any = await rechargeWallet({ amount: rechargeAmount.value, channel: payChannel.value })
      const data = res.data

      if (data.status === 'SUCCESS') {
        ElMessage.success('充值成功')
        loadWallet()
      } else if (data.status === 'PENDING') {
        currentOrderNo.value = data.orderNo
        if (data.payUrl) {
          // 微信二维码
          payUrl.value = data.payUrl
          qrVisible.value = true
        } else if (data.payForm) {
          // 支付宝表单，新窗口打开
          const win = window.open('', '_blank')
          if (win) { win.document.write(data.payForm); win.document.close() }
        }
      }
    } finally { loading.value = false }
  }

  async function checkPayStatus() {
    const res: any = await queryOrderStatus(currentOrderNo.value)
    if (res.data.paid) {
      ElMessage.success('支付成功')
      qrVisible.value = false
      loadWallet()
    } else {
      ElMessage.info('尚未检测到支付，请稍候...')
    }
  }

  onMounted(() => { loadWallet(); loadChannels() })
</script>

<style scoped>
  .wallet-info { text-align: center; padding: 20px; }
  .quick-amount { margin-top: 8px; display: flex; gap: 8px; }
  .qr-container { text-align: center; }
  .qr-code { padding: 20px; margin: 16px auto; background: #f5f5f5; border-radius: 8px; word-break: break-all; font-family: monospace; font-size: 12px; }
  .qr-amount { font-size: 18px; color: #e6a23c; font-weight: bold; }
</style>

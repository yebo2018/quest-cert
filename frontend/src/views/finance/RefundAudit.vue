<template>
  <el-card>
    <template #header><span>退款审核</span></template>
    <el-table :data="orders" stripe v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column prop="amount" label="金额" width="100"><template #default="{row}">¥{{row.amount}}</template></el-table-column>
      <el-table-column prop="remark" label="订单备注" show-overflow-tooltip />
      <el-table-column prop="refundReason" label="退款原因" show-overflow-tooltip />
      <el-table-column prop="createTime" label="申请时间" width="170" />
      <el-table-column label="操作" width="160">
        <template #default="{row}">
          <el-button size="small" type="success" @click="audit(row.id, true)">通过</el-button>
          <el-button size="small" type="danger" @click="audit(row.id, false)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { ElMessage } from 'element-plus'
  import request from '@/utils/request'

  const loading = ref(false)
  const orders = ref<any[]>([])

  async function loadOrders() {
    loading.value = true
    try {
      const r: any = await request.get('/finance/orders', { params: { page: 1, size: 50, status: 1 } })
      // 筛选 refundStatus=1 的订单
      orders.value = (r.data.records || []).filter((o: any) => o.refundStatus === 1)
    } finally { loading.value = false }
  }

  async function audit(orderId: number, approved: boolean) {
    await request.post(`/payment/orders/${orderId}/refund-audit`, { approved })
    ElMessage.success(approved ? '已通过退款' : '已拒绝')
    loadOrders()
  }

  onMounted(loadOrders)
</script>

<template>
  <el-card>
    <template #header><span>我的订单</span></template>
    <el-table :data="orders" stripe>
      <el-table-column prop="orderNo" label="订单号" width="220" />
      <el-table-column label="类型" width="100">
        <template #default="{ row }">{{ row.orderType === 1 ? '充值' : '购买考试' }}</template>
      </el-table-column>
      <el-table-column prop="amount" label="金额" width="100">
        <template #default="{ row }">¥{{ row.amount }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusColors[row.status]" size="small">{{ statusLabels[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      <el-table-column prop="createTime" label="时间" width="170" />
      <el-table-column label="操作" width="80">
        <template #default="{ row }">
          <el-button v-if="row.status === 1 && row.orderType === 2" size="small" type="warning" @click="handleRefund(row)">退款</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" v-model:current-page="page" :total="total" :page-size="10" @current-change="loadOrders" />
  </el-card>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { getMyOrders, refundOrder } from '@/api/payment'

  const statusLabels: Record<number, string> = { 0: '待支付', 1: '已支付', 2: '已退款', 3: '已取消' }
  const statusColors: Record<number, 'info' | 'success' | 'warning' | 'danger'> = { 0: 'info', 1: 'success', 2: 'warning', 3: 'danger' }

  const orders = ref<any[]>([])
  const total = ref(0)
  const page = ref(1)

  async function loadOrders() {
    const r: any = await getMyOrders({ page: page.value, size: 10 })
    orders.value = r.data.records
    total.value = r.data.total
  }

  async function handleRefund(row: any) {
    await ElMessageBox.confirm('确定申请退款吗？', '确认')
    await refundOrder(row.id)
    ElMessage.success('退款成功')
    loadOrders()
  }

  onMounted(loadOrders)
</script>

<style scoped>
  .pagination { margin-top: 16px; justify-content: flex-end; }
</style>

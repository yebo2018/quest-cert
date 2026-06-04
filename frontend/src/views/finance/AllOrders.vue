<template>
  <el-card>
    <template #header><span>全部订单</span></template>
    <el-form :inline="true">
      <el-form-item><el-select v-model="query.orderType" placeholder="类型" clearable><el-option label="充值" :value="1" /><el-option label="购考" :value="2" /></el-select></el-form-item>
      <el-form-item><el-select v-model="query.status" placeholder="状态" clearable><el-option label="已支付" :value="1" /><el-option label="已退款" :value="2" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
    </el-form>
    <el-table :data="orders" stripe>
      <el-table-column prop="orderNo" label="订单号" width="220" />
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column label="类型" width="80"><template #default="{row}">{{ row.orderType === 1 ? '充值' : '购考' }}</template></el-table-column>
      <el-table-column prop="amount" label="金额" width="100"><template #default="{row}">¥{{ row.amount }}</template></el-table-column>
      <el-table-column label="状态" width="90"><template #default="{row}"><el-tag size="small">{{ (['待支付','已支付','已退款','已取消'])[row.status] }}</el-tag></template></el-table-column>
      <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      <el-table-column prop="createTime" label="时间" width="170" />
    </el-table>
    <el-pagination class="pagination" v-model:current-page="query.page" :total="total" :page-size="10" @current-change="load" />
  </el-card>
</template>

<script setup lang="ts">
  import { ref, reactive, onMounted } from 'vue'
  import { getAllOrders } from '@/api/finance'
  const orders = ref<any[]>([])
  const total = ref(0)
  const query = reactive({ page: 1, size: 10, orderType: undefined as number|undefined, status: undefined as number|undefined })
  async function load() { const r: any = await getAllOrders(query); orders.value = r.data.records; total.value = r.data.total }
  onMounted(load)
</script>
<style scoped>.pagination{margin-top:16px;justify-content:flex-end}</style>

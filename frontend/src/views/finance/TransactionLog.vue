<template>
  <el-card>
    <template #header><span>交易流水</span></template>
    <el-form :inline="true">
      <el-form-item><el-select v-model="query.type" placeholder="类型" clearable><el-option label="收入" :value="1" /><el-option label="支出" :value="2" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
    </el-form>
    <el-table :data="list" stripe>
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column label="类型" width="80"><template #default="{row}"><el-tag :type="row.type===1?'success':'danger'" size="small">{{ row.type===1?'收入':'支出' }}</el-tag></template></el-table-column>
      <el-table-column prop="amount" label="金额" width="100"><template #default="{row}">¥{{ row.amount }}</template></el-table-column>
      <el-table-column prop="balanceAfter" label="余额" width="100"><template #default="{row}">¥{{ row.balanceAfter }}</template></el-table-column>
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column prop="createTime" label="时间" width="170" />
    </el-table>
    <el-pagination class="pagination" v-model:current-page="query.page" :total="total" :page-size="10" @current-change="load" />
  </el-card>
</template>

<script setup lang="ts">
  import { ref, reactive, onMounted } from 'vue'
  import { getTransactions } from '@/api/finance'
  const list = ref<any[]>([])
  const total = ref(0)
  const query = reactive({ page: 1, size: 10, type: undefined as number|undefined })
  async function load() { const r: any = await getTransactions(query); list.value = r.data.records; total.value = r.data.total }
  onMounted(load)
</script>
<style scoped>.pagination{margin-top:16px;justify-content:flex-end}</style>

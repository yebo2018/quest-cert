<template>
  <div>
    <el-row :gutter="20" style="margin-bottom:20px">
      <el-col :span="5"><el-card shadow="hover"><el-statistic title="今日收入" :value="Number(data.todayIncome)" :precision="2" prefix="¥" /></el-card></el-col>
      <el-col :span="5"><el-card shadow="hover"><el-statistic title="本月收入" :value="Number(data.monthIncome)" :precision="2" prefix="¥" /></el-card></el-col>
      <el-col :span="5"><el-card shadow="hover"><el-statistic title="总收入" :value="Number(data.totalIncome)" :precision="2" prefix="¥" /></el-card></el-col>
      <el-col :span="5"><el-card shadow="hover"><el-statistic title="总订单数" :value="Number(data.totalOrders)" /></el-card></el-col>
      <el-col :span="4"><el-card shadow="hover"><el-statistic title="总退款" :value="Number(data.totalRefund)" :precision="2" prefix="¥" /></el-card></el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { getFinanceOverview } from '@/api/finance'
  const data = ref<any>({ todayIncome: 0, monthIncome: 0, totalIncome: 0, totalOrders: 0, totalRefund: 0 })
  onMounted(async () => { const r: any = await getFinanceOverview(); data.value = r.data })
</script>

<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="layout-aside">
      <div class="logo">
        <h2>Quest-Cert</h2>
      </div>
      <el-menu :default-active="route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-sub-menu v-if="userStore.hasRole('SUPER_ADMIN') || userStore.hasRole('TEACHER')" index="question-menu">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>题库管理</span>
          </template>
          <el-menu-item index="/question/bank">题目列表</el-menu-item>
          <el-menu-item index="/question/categories">分类管理</el-menu-item>
        </el-sub-menu>
        <el-sub-menu v-if="userStore.hasRole('SUPER_ADMIN') || userStore.hasRole('TEACHER')" index="paper-menu">
          <template #title>
            <el-icon><Notebook /></el-icon>
            <span>试卷管理</span>
          </template>
          <el-menu-item index="/paper/list">试卷列表</el-menu-item>
          <el-menu-item index="/paper/compose?mode=manual">手动组卷</el-menu-item>
          <el-menu-item index="/paper/compose?mode=auto">智能组卷</el-menu-item>
        </el-sub-menu>
        <el-menu-item v-if="userStore.hasRole('SUPER_ADMIN') || userStore.hasRole('TEACHER')" index="/exam/manage">
          <el-icon><Timer /></el-icon>
          <span>考试管理</span>
        </el-menu-item>
        <el-menu-item v-if="userStore.hasRole('SUPER_ADMIN') || userStore.hasRole('TEACHER')" index="/exam/classes">
          <el-icon><School /></el-icon>
          <span>班级管理</span>
        </el-menu-item>
        <el-menu-item v-if="userStore.hasRole('SUPER_ADMIN') || userStore.hasRole('TEACHER')" index="/exam/grading">
          <el-icon><Checked /></el-icon>
          <span>阅卷管理</span>
        </el-menu-item>
        <el-menu-item v-if="userStore.hasRole('SUPER_ADMIN') || userStore.hasRole('TEACHER')" index="/exam/statistics">
          <el-icon><DataAnalysis /></el-icon>
          <span>考试统计</span>
        </el-menu-item>
        <el-menu-item index="/exam/list">
          <el-icon><Edit /></el-icon>
          <span>我的考试</span>
        </el-menu-item>
        <el-menu-item index="/exam/my-records">
          <el-icon><Trophy /></el-icon>
          <span>我的成绩</span>
        </el-menu-item>
        <el-menu-item index="/exam/wrong-questions">
          <el-icon><WarningFilled /></el-icon>
          <span>错题本</span>
        </el-menu-item>
        <el-menu-item index="/payment/wallet">
          <el-icon><Wallet /></el-icon>
          <span>我的钱包</span>
        </el-menu-item>
        <el-menu-item index="/payment/orders">
          <el-icon><List /></el-icon>
          <span>我的订单</span>
        </el-menu-item>
        <el-sub-menu v-if="userStore.hasRole('SUPER_ADMIN') || userStore.hasRole('FINANCE')" index="finance-menu">
          <template #title>
            <el-icon><Money /></el-icon>
            <span>财务管理</span>
          </template>
          <el-menu-item index="/finance/overview">财务总览</el-menu-item>
          <el-menu-item index="/finance/orders">全部订单</el-menu-item>
          <el-menu-item index="/finance/transactions">交易流水</el-menu-item>
          <el-menu-item index="/finance/refund-audit">退款审核</el-menu-item>
        </el-sub-menu>
        <el-menu-item v-if="userStore.hasRole('SUPER_ADMIN')" index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item v-if="userStore.hasRole('SUPER_ADMIN')" index="/admin/backup">
          <el-icon><FolderOpened /></el-icon>
          <span>数据备份</span>
        </el-menu-item>
        <el-menu-item v-if="userStore.hasRole('SUPER_ADMIN')" index="/admin/pay-config">
          <el-icon><Money /></el-icon>
          <span>支付配置</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout-header">
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              {{ userStore.userInfo.nickname || userStore.userInfo.username || '用户' }}
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
  import { HomeFilled, User, ArrowDown, Document, Notebook, Timer, Edit, Checked, DataAnalysis, Trophy, WarningFilled, Wallet, List, Money, FolderOpened, OfficeBuilding as School } from '@element-plus/icons-vue'
  import { useUserStore } from '@/stores/user'
  import { useRoute } from 'vue-router'

  const userStore = useUserStore()
  const route = useRoute()

  function handleLogout() {
    userStore.logout()
  }
</script>

<style scoped>
  .layout-container {
    height: 100vh;
  }

  .layout-aside {
    background-color: #304156;
    overflow-y: auto;
  }

  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
  }

  .logo h2 {
    margin: 0;
    font-size: 18px;
  }

  .layout-header {
    background-color: #fff;
    border-bottom: 1px solid #e6e6e6;
    display: flex;
    align-items: center;
    justify-content: flex-end;
    padding: 0 20px;
  }

  .header-right {
    display: flex;
    align-items: center;
  }

  .user-info {
    cursor: pointer;
    display: flex;
    align-items: center;
    font-size: 14px;
  }

  .layout-main {
    background-color: #f5f7fa;
  }
</style>

<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="总用户数" :value="0" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="题库总量" :value="0" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="考试场次" :value="0" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="今日参考" :value="0" />
        </el-card>
      </el-col>
    </el-row>

    <el-card class="dashboard-welcome" style="margin-top: 20px">
      <h3>欢迎使用 Quest-Cert 认证考试系统</h3>
      <p>系统正在搭建中，更多功能即将上线...</p>
    </el-card>
  </div>
</template>

<script setup lang="ts">
  // Dashboard placeholder - 后续添加数据加载逻辑
</script>

<style scoped>
  .dashboard {
    padding: 20px;
  }

  .dashboard-welcome {
    text-align: center;
  }

  .dashboard-welcome h3 {
    color: #303133;
  }

  .dashboard-welcome p {
    color: #909399;
  }
</style>

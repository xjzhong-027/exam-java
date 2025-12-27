<template>
  <Layout>
    <div class="dashboard">
      <el-row :gutter="20">
        <el-col :span="24">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>欢迎，{{ userStore.userInfo?.realName }}</span>
              </div>
            </template>
            <div class="welcome-content">
              <h3>欢迎使用在线考试系统</h3>
              <p>您的角色：{{ getRoleName(userStore.userInfo?.role) }}</p>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col v-if="userStore.isStudent()" :span="24">
          <el-card>
            <template #header>
              <span>可参加的考试</span>
            </template>
            <el-empty description="暂无考试" />
          </el-card>
        </el-col>

        <el-col v-if="userStore.isTeacher()" :span="12">
          <el-card>
            <template #header>
              <span>我创建的考试</span>
            </template>
            <el-empty description="暂无考试" />
          </el-card>
        </el-col>

        <el-col v-if="userStore.isTeacher()" :span="12">
          <el-card>
            <template #header>
              <span>待评分题目</span>
            </template>
            <el-empty description="暂无待评分题目" />
          </el-card>
        </el-col>
      </el-row>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import Layout from '@/components/Layout/index.vue'
import { useUserStore } from '@/stores/user'
import type { UserRole } from '@/types/user'

const userStore = useUserStore()

const getRoleName = (role?: UserRole): string => {
  const roleMap = {
    STUDENT: '学生',
    TEACHER: '教师',
    ADMIN: '管理员'
  }
  return role ? roleMap[role] : '未知'
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.card-header {
  font-weight: bold;
  font-size: 16px;
}

.welcome-content {
  text-align: center;
  padding: 40px 0;
}

.welcome-content h3 {
  margin: 0 0 10px 0;
  color: #303133;
}

.welcome-content p {
  margin: 0;
  color: #909399;
}
</style>


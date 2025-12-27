<template>
  <div class="profile">
    <el-card>
      <template #header>
        <span>个人中心</span>
      </template>

      <div v-if="userStore.userInfo" class="profile-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户ID">{{ userStore.userInfo.id }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ userStore.userInfo.username }}</el-descriptions-item>
          <el-descriptions-item label="真实姓名">{{ userStore.userInfo.realName }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ userStore.userInfo.email }}</el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag :type="getRoleType(userStore.userInfo.role)">
              {{ getRoleText(userStore.userInfo.role) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">
            {{ formatDateTime(userStore.userInfo.createdAt) }}
          </el-descriptions-item>
        </el-descriptions>

        <div style="margin-top: 30px">
          <el-button type="primary" @click="handleEdit">编辑信息</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/format'
import type { UserRole } from '@/types/user'

const router = useRouter()
const userStore = useUserStore()

const getRoleText = (role?: UserRole): string => {
  const roleMap = {
    STUDENT: '学生',
    TEACHER: '教师',
    ADMIN: '管理员'
  }
  return role ? roleMap[role] : '未知'
}

const getRoleType = (role?: UserRole): string => {
  const typeMap = {
    STUDENT: 'success',
    TEACHER: 'warning',
    ADMIN: 'danger'
  }
  return role ? typeMap[role] : 'info'
}

const handleEdit = () => {
  // 编辑功能待实现
  ElMessage.info('编辑功能开发中')
}
</script>

<style scoped>
.profile {
  padding: 20px;
}

.profile-content {
  padding: 20px 0;
}
</style>

<template>
  <div class="exam-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>考试列表</span>
          <el-button v-if="userStore.isTeacher()" type="primary" @click="goCreate">
            <el-icon><Plus /></el-icon>
            创建考试
          </el-button>
        </div>
      </template>

      <!-- 筛选区域 -->
      <div class="filter-area">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索考试标题"
          style="width: 300px"
          clearable
          @clear="loadExams"
          @keyup.enter="loadExams"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select
          v-model="filterStatus"
          placeholder="筛选状态"
          style="width: 150px; margin-left: 10px"
          clearable
          @change="loadExams"
        >
          <el-option label="未开始" value="NOT_STARTED" />
          <el-option label="进行中" value="IN_PROGRESS" />
          <el-option label="已结束" value="ENDED" />
        </el-select>
        <el-button type="primary" style="margin-left: 10px" @click="loadExams">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button @click="resetFilter">重置</el-button>
      </div>

      <!-- 表格 -->
      <el-table
        v-loading="loading"
        :data="examList"
        style="width: 100%; margin-top: 20px"
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="考试标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
        <el-table-column prop="startTime" label="开始时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长（分钟）" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewDetail(row.id)">查看</el-button>
            <el-button
              v-if="userStore.isTeacher() && row.creatorId === userStore.userInfo?.id"
              link
              type="warning"
              @click="editExam(row.id)"
            >
              编辑
            </el-button>
            <el-button
              v-if="userStore.isStudent() && row.status === 'IN_PROGRESS'"
              link
              type="success"
              @click="takeExam(row.id)"
            >
              参加考试
            </el-button>
            <el-button
              v-if="userStore.isTeacher() && row.creatorId === userStore.userInfo?.id"
              link
              type="danger"
              @click="handleDelete(row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty v-if="!loading && examList.length === 0" description="暂无考试数据" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getAllExams, getExamsByStatus, getExamsByCreatorId, deleteExam } from '@/api/exam'
import { formatDateTime } from '@/utils/format'
import type { Exam } from '@/types/exam'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const examList = ref<Exam[]>([])
const searchKeyword = ref('')
const filterStatus = ref<string>('')

// 加载考试列表
const loadExams = async () => {
  loading.value = true
  try {
    let exams: Exam[] = []

    // 如果是教师，只显示自己创建的考试
    if (userStore.isTeacher() && userStore.userInfo?.id) {
      exams = await getExamsByCreatorId(userStore.userInfo.id)
    } else {
      // 学生显示所有考试
      if (filterStatus.value) {
        exams = await getExamsByStatus(filterStatus.value)
      } else {
        exams = await getAllExams()
      }
    }

    // 搜索过滤
    if (searchKeyword.value) {
      exams = exams.filter((exam) =>
        exam.title.toLowerCase().includes(searchKeyword.value.toLowerCase())
      )
    }

    examList.value = exams
  } catch (error) {
    console.error('加载考试列表失败', error)
  } finally {
    loading.value = false
  }
}

// 重置筛选
const resetFilter = () => {
  searchKeyword.value = ''
  filterStatus.value = ''
  loadExams()
}

// 获取状态文本
const getStatusText = (status: string): string => {
  const statusMap: Record<string, string> = {
    NOT_STARTED: '未开始',
    IN_PROGRESS: '进行中',
    ENDED: '已结束'
  }
  return statusMap[status] || status
}

// 获取状态类型
const getStatusType = (status: string): string => {
  const typeMap: Record<string, string> = {
    NOT_STARTED: 'info',
    IN_PROGRESS: 'success',
    ENDED: 'warning'
  }
  return typeMap[status] || ''
}

// 查看详情
const viewDetail = (id: number) => {
  router.push(`/exams/${id}`)
}

// 编辑考试
const editExam = (id: number) => {
  router.push(`/exams/${id}/edit`)
}

// 参加考试
const takeExam = (id: number) => {
  router.push(`/exams/${id}/take`)
}

// 删除考试
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这个考试吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteExam(id)
    ElMessage.success('删除成功')
    loadExams()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败', error)
    }
  }
}

// 创建考试
const goCreate = () => {
  router.push('/exams/create')
}

onMounted(() => {
  loadExams()
})
</script>

<style scoped>
.exam-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-area {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}
</style>

import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { ElMessage } from 'element-plus'
import { storage } from '@/utils/storage'
import type { User } from '@/types/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register/index.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('@/components/Layout/index.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard/index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'exams',
        name: 'ExamList',
        component: () => import('@/views/Exam/List.vue'),
        meta: { title: '考试列表' }
      },
      {
        path: 'exams/create',
        name: 'ExamCreate',
        component: () => import('@/views/Exam/Create.vue'),
        meta: { title: '创建考试', roles: ['TEACHER', 'ADMIN'] }
      },
      {
        path: 'exams/:id',
        name: 'ExamDetail',
        component: () => import('@/views/Exam/Detail.vue'),
        meta: { title: '考试详情' }
      },
      {
        path: 'exams/:id/edit',
        name: 'ExamEdit',
        component: () => import('@/views/Exam/Edit.vue'),
        meta: { title: '编辑考试', roles: ['TEACHER', 'ADMIN'] }
      },
      {
        path: 'exams/:id/take',
        name: 'ExamTake',
        component: () => import('@/views/Exam/Take.vue'),
        meta: { title: '参加考试', roles: ['STUDENT'] }
      },
      {
        path: 'questions',
        name: 'QuestionList',
        component: () => import('@/views/Question/List.vue'),
        meta: { title: '题目列表', roles: ['TEACHER', 'ADMIN'] }
      },
      {
        path: 'questions/create',
        name: 'QuestionCreate',
        component: () => import('@/views/Question/Create.vue'),
        meta: { title: '创建题目', roles: ['TEACHER', 'ADMIN'] }
      },
      {
        path: 'questions/:id',
        name: 'QuestionDetail',
        component: () => import('@/views/Question/Detail.vue'),
        meta: { title: '题目详情', roles: ['TEACHER', 'ADMIN'] }
      },
      {
        path: 'questions/:id/edit',
        name: 'QuestionEdit',
        component: () => import('@/views/Question/Edit.vue'),
        meta: { title: '编辑题目', roles: ['TEACHER', 'ADMIN'] }
      },
      {
        path: 'scores',
        name: 'ScoreList',
        component: () => import('@/views/Score/List.vue'),
        meta: { title: '成绩列表' }
      },
      {
        path: 'scores/pending',
        name: 'ScorePending',
        component: () => import('@/views/Score/Pending.vue'),
        meta: { title: '待批改', roles: ['TEACHER', 'ADMIN'] }
      },
      {
        path: 'scores/:id',
        name: 'ScoreDetail',
        component: () => import('@/views/Score/Detail.vue'),
        meta: { title: '成绩详情' }
      },
      {
        path: 'exams/:id/scores',
        name: 'ExamScores',
        component: () => import('@/views/Score/ExamScores.vue'),
        meta: { title: '考试成绩', roles: ['TEACHER', 'ADMIN'] }
      },
      {
        path: 'scores/grade/:examRecordId',
        name: 'ScoreGrade',
        component: () => import('@/views/Score/Grade.vue'),
        meta: { title: '手动评分', roles: ['TEACHER', 'ADMIN'] }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile/index.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '404' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 检查是否需要登录
  if (to.meta.requiresAuth) {
    const userInfo = storage.get<User>('userInfo')
    if (!userInfo) {
      next({ name: 'Login', query: { redirect: to.fullPath } })
      return
    }

    // 检查角色权限
    if (to.meta.roles) {
      if (!to.meta.roles.includes(userInfo.role)) {
        ElMessage.warning('您没有权限访问此页面')
        next({ name: 'Dashboard' })
        return
      }
    }
  }

  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 在线考试系统`
  }

  next()
})

export default router

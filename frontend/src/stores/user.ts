import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { User } from '@/types/user'
import { storage } from '@/utils/storage'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref<User | null>(null)

  // 初始化用户信息
  const initUser = () => {
    const stored = storage.get<User>('userInfo')
    if (stored) {
      userInfo.value = stored
    }
  }

  // 设置用户信息
  const setUser = (user: User) => {
    userInfo.value = user
    storage.set('userInfo', user)
  }

  // 清除用户信息
  const clearUser = () => {
    userInfo.value = null
    storage.remove('userInfo')
  }

  // 获取用户角色
  const getUserRole = (): string | null => {
    return userInfo.value?.role || null
  }

  // 检查是否为管理员
  const isAdmin = (): boolean => {
    return userInfo.value?.role === 'ADMIN'
  }

  // 检查是否为教师
  const isTeacher = (): boolean => {
    return userInfo.value?.role === 'TEACHER' || isAdmin()
  }

  // 检查是否为学生
  const isStudent = (): boolean => {
    return userInfo.value?.role === 'STUDENT'
  }

  // 初始化
  initUser()

  return {
    userInfo,
    setUser,
    clearUser,
    getUserRole,
    isAdmin,
    isTeacher,
    isStudent
  }
})


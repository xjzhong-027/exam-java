import request from '@/utils/request'
import type { User, UserRegisterDTO, UserUpdateDTO } from '@/types/user'

/**
 * 用户注册
 */
export function register(data: UserRegisterDTO): Promise<User> {
  return request.post('/users/register', data)
}

/**
 * 根据ID获取用户信息
 */
export function getUserById(id: number): Promise<User> {
  return request.get(`/users/${id}`)
}

/**
 * 根据用户名获取用户信息
 */
export function getUserByUsername(username: string): Promise<User> {
  return request.get(`/users/username/${username}`)
}

/**
 * 更新用户信息
 */
export function updateUser(id: number, data: UserUpdateDTO): Promise<User> {
  return request.put(`/users/${id}`, data)
}

/**
 * 获取所有用户列表
 */
export function getAllUsers(): Promise<User[]> {
  return request.get('/users')
}

/**
 * 删除用户
 */
export function deleteUser(id: number): Promise<void> {
  return request.delete(`/users/${id}`)
}


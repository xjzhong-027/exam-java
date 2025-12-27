import request from '@/utils/request'
import type { Exam, ExamCreateDTO, ExamUpdateDTO } from '@/types/exam'

/**
 * 创建考试
 */
export function createExam(data: ExamCreateDTO): Promise<Exam> {
  return request.post('/exams', data)
}

/**
 * 获取考试列表
 */
export function getAllExams(): Promise<Exam[]> {
  return request.get('/exams')
}

/**
 * 根据ID获取考试详情
 */
export function getExamById(id: number): Promise<Exam> {
  return request.get(`/exams/${id}`)
}

/**
 * 根据创建者获取考试列表
 */
export function getExamsByCreatorId(creatorId: number): Promise<Exam[]> {
  return request.get(`/exams/creator/${creatorId}`)
}

/**
 * 根据状态获取考试列表
 */
export function getExamsByStatus(status: string): Promise<Exam[]> {
  return request.get(`/exams/status/${status}`)
}

/**
 * 更新考试信息
 */
export function updateExam(id: number, data: ExamUpdateDTO): Promise<Exam> {
  return request.put(`/exams/${id}`, data)
}

/**
 * 更新考试状态
 */
export function updateExamStatus(id: number, status: string): Promise<Exam> {
  return request.put(`/exams/${id}/status`, { status })
}

/**
 * 删除考试
 */
export function deleteExam(id: number): Promise<void> {
  return request.delete(`/exams/${id}`)
}


package com.exam.service;

import com.exam.dto.ExamCreateDTO;
import com.exam.dto.ExamUpdateDTO;
import com.exam.vo.ExamVO;

import java.util.List;

/**
 * 考试服务接口
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
public interface ExamService {
    
    /**
     * 创建考试
     */
    ExamVO createExam(ExamCreateDTO examCreateDTO);
    
    /**
     * 根据ID获取考试信息
     */
    ExamVO getExamById(Long id);
    
    /**
     * 获取所有考试列表
     */
    List<ExamVO> getAllExams();
    
    /**
     * 根据创建者ID获取考试列表
     */
    List<ExamVO> getExamsByCreatorId(Long creatorId);
    
    /**
     * 根据状态获取考试列表
     */
    List<ExamVO> getExamsByStatus(String status);
    
    /**
     * 更新考试信息
     */
    ExamVO updateExam(Long id, ExamUpdateDTO examUpdateDTO);
    
    /**
     * 更新考试状态
     */
    ExamVO updateExamStatus(Long id, String status);
    
    /**
     * 删除考试
     */
    void deleteExam(Long id);
}


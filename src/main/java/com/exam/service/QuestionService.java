package com.exam.service;

import com.exam.dto.QuestionCreateDTO;
import com.exam.dto.QuestionUpdateDTO;
import com.exam.vo.QuestionVO;

import java.util.List;

/**
 * 题目服务接口
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
public interface QuestionService {
    
    /**
     * 创建题目
     */
    QuestionVO createQuestion(QuestionCreateDTO questionCreateDTO);
    
    /**
     * 获取所有题目列表
     */
    List<QuestionVO> getAllQuestions();
    
    /**
     * 根据ID获取题目信息
     */
    QuestionVO getQuestionById(Long id);
    
    /**
     * 根据考试ID获取题目列表
     */
    List<QuestionVO> getQuestionsByExamId(Long examId);
    
    /**
     * 根据考试ID和类型获取题目列表
     */
    List<QuestionVO> getQuestionsByExamIdAndType(Long examId, String type);
    
    /**
     * 更新题目信息
     */
    QuestionVO updateQuestion(Long id, QuestionUpdateDTO questionUpdateDTO);
    
    /**
     * 删除题目
     */
    void deleteQuestion(Long id);
}


package com.exam.service;

import com.exam.dto.AnswerBatchSubmitDTO;
import com.exam.dto.AnswerSubmitDTO;
import com.exam.vo.AnswerVO;
import com.exam.vo.ExamRecordVO;

import java.util.List;

/**
 * 答题服务接口
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
public interface AnswerService {
    
    /**
     * 参加考试（创建考试记录）
     */
    ExamRecordVO participateExam(Long examId, Long studentId);
    
    /**
     * 提交答案
     */
    AnswerVO submitAnswer(AnswerSubmitDTO answerSubmitDTO);
    
    /**
     * 批量提交答案
     */
    List<AnswerVO> batchSubmitAnswers(AnswerBatchSubmitDTO answerBatchSubmitDTO);
    
    /**
     * 提交考试（完成答题）
     */
    ExamRecordVO submitExam(Long examRecordId);
    
    /**
     * 根据考试记录ID获取答案列表
     */
    List<AnswerVO> getAnswersByExamRecordId(Long examRecordId);
    
    /**
     * 根据ID获取答案信息
     */
    AnswerVO getAnswerById(Long id);
    
    /**
     * 根据考试记录ID获取考试记录
     */
    ExamRecordVO getExamRecordById(Long examRecordId);
}


package com.exam.service;

import com.exam.vo.ScoreVO;

import java.util.List;
import java.util.Map;

/**
 * 成绩服务接口
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
public interface ScoreService {
    
    /**
     * 计算成绩（自动评分）
     */
    ScoreVO calculateScore(Long examRecordId);
    
    /**
     * 手动评分（主观题）
     */
    ScoreVO manualGrade(Long scoreId, Integer manualScore);
    
    /**
     * 根据ID获取成绩信息
     */
    ScoreVO getScoreById(Long id);
    
    /**
     * 根据考试记录ID获取成绩
     */
    ScoreVO getScoreByExamRecordId(Long examRecordId);
    
    /**
     * 根据考试ID获取所有成绩列表
     */
    List<ScoreVO> getScoresByExamId(Long examId);
    
    /**
     * 获取成绩统计信息
     */
    Map<String, Object> getScoreStatistics(Long examId);
}


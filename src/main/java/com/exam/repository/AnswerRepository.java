package com.exam.repository;

import com.exam.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 答案Repository
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {
    
    /**
     * 根据考试记录ID查找答案列表
     */
    List<Answer> findByExamRecordId(Long examRecordId);
    
    /**
     * 根据考试记录ID和题目ID查找答案
     */
    Optional<Answer> findByExamRecordIdAndQuestionId(Long examRecordId, Long questionId);
}


package com.exam.repository;

import com.exam.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 题目Repository
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    
    /**
     * 根据考试ID查找题目列表
     */
    List<Question> findByExamId(Long examId);
    
    /**
     * 根据考试ID和题目类型查找题目列表
     */
    List<Question> findByExamIdAndType(Long examId, String type);
}


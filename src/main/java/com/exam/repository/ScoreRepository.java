package com.exam.repository;

import com.exam.entity.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 成绩Repository
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Repository
public interface ScoreRepository extends JpaRepository<Score, Long> {
    
    /**
     * 根据考试记录ID查找成绩
     */
    Optional<Score> findByExamRecordId(Long examRecordId);
    
    /**
     * 根据考试ID查找成绩列表（需要通过ExamRecord关联）
     */
    // 这个方法需要在Service层通过ExamRecord查询
}


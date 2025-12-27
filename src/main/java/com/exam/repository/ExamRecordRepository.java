package com.exam.repository;

import com.exam.entity.ExamRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 考试记录Repository
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Repository
public interface ExamRecordRepository extends JpaRepository<ExamRecord, Long> {
    
    /**
     * 根据考试ID查找考试记录列表
     */
    List<ExamRecord> findByExamId(Long examId);
    
    /**
     * 根据学生ID查找考试记录列表
     */
    List<ExamRecord> findByStudentId(Long studentId);
    
    /**
     * 根据考试ID和学生ID查找考试记录
     */
    Optional<ExamRecord> findByExamIdAndStudentId(Long examId, Long studentId);
}


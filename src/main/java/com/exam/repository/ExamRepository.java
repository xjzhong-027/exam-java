package com.exam.repository;

import com.exam.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 考试Repository
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
    
    /**
     * 根据创建者ID查找考试列表
     */
    List<Exam> findByCreatorId(Long creatorId);
    
    /**
     * 根据状态查找考试列表
     */
    List<Exam> findByStatus(String status);
}


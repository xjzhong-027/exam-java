package com.exam.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 考试记录实体类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "exam_record")
public class ExamRecord {
    
    /**
     * 记录ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 考试ID
     */
    @Column(nullable = false, name = "exam_id")
    private Long examId;
    
    /**
     * 学生ID
     */
    @Column(nullable = false, name = "student_id")
    private Long studentId;
    
    /**
     * 开始答题时间
     */
    @Column(nullable = false, name = "start_time")
    private LocalDateTime startTime;
    
    /**
     * 提交时间
     */
    @Column(name = "submit_time")
    private LocalDateTime submitTime;
    
    /**
     * 状态：IN_PROGRESS（进行中）、SUBMITTED（已提交）
     */
    @Column(nullable = false, length = 20)
    private String status;
    
    /**
     * 创建时间
     */
    @Column(nullable = false, updatable = false, name = "created_at")
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @Column(nullable = false, name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * 保存前自动设置时间
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (startTime == null) {
            startTime = LocalDateTime.now();
        }
    }
    
    /**
     * 更新前自动更新时间
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}


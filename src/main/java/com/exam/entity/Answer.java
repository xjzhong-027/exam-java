package com.exam.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 答案实体类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "answer")
public class Answer {
    
    /**
     * 答案ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 考试记录ID
     */
    @Column(nullable = false, name = "exam_record_id")
    private Long examRecordId;
    
    /**
     * 题目ID
     */
    @Column(nullable = false, name = "question_id")
    private Long questionId;
    
    /**
     * 答案内容
     */
    @Column(name = "answer_content", columnDefinition = "TEXT")
    private String answerContent;
    
    /**
     * 是否正确（客观题）
     */
    @Column(name = "is_correct")
    private Boolean isCorrect;
    
    /**
     * 得分
     */
    @Column
    private Integer score;
    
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
    }
    
    /**
     * 更新前自动更新时间
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}


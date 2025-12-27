package com.exam.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 题目实体类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "question")
public class Question {
    
    /**
     * 题目ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 所属考试ID
     */
    @Column(nullable = false, name = "exam_id")
    private Long examId;
    
    /**
     * 题目类型：SINGLE_CHOICE（单选）、MULTIPLE_CHOICE（多选）、TRUE_FALSE（判断）、SHORT_ANSWER（简答）
     */
    @Column(nullable = false, length = 20)
    private String type;
    
    /**
     * 题目内容
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    /**
     * 选项（JSON格式）
     */
    @Column(columnDefinition = "TEXT")
    private String options;
    
    /**
     * 正确答案
     */
    @Column(name = "correct_answer", columnDefinition = "TEXT")
    private String correctAnswer;
    
    /**
     * 分值
     */
    @Column(nullable = false)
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


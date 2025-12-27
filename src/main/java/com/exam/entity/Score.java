package com.exam.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 成绩实体类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "score")
public class Score {
    
    /**
     * 成绩ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 考试记录ID
     */
    @Column(nullable = false, unique = true, name = "exam_record_id")
    private Long examRecordId;
    
    /**
     * 总分
     */
    @Column(nullable = false, name = "total_score")
    private Integer totalScore;
    
    /**
     * 自动评分（客观题）
     */
    @Column(nullable = false, name = "auto_score")
    private Integer autoScore;
    
    /**
     * 手动评分（主观题）
     */
    @Column(name = "manual_score")
    private Integer manualScore;
    
    /**
     * 是否已评分
     */
    @Column(nullable = false, name = "is_graded")
    private Boolean isGraded;
    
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
        if (isGraded == null) {
            isGraded = false;
        }
        if (autoScore == null) {
            autoScore = 0;
        }
        if (totalScore == null) {
            totalScore = 0;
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


package com.exam.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 考试实体类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "exam")
public class Exam {
    
    /**
     * 考试ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 考试标题
     */
    @Column(nullable = false, length = 200)
    private String title;
    
    /**
     * 考试描述
     */
    @Column(columnDefinition = "TEXT")
    private String description;
    
    /**
     * 创建者ID
     */
    @Column(nullable = false, name = "creator_id")
    private Long creatorId;
    
    /**
     * 开始时间
     */
    @Column(nullable = false, name = "start_time")
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    @Column(nullable = false, name = "end_time")
    private LocalDateTime endTime;
    
    /**
     * 考试时长（分钟）
     */
    @Column(nullable = false)
    private Integer duration;
    
    /**
     * 状态：NOT_STARTED（未开始）、IN_PROGRESS（进行中）、ENDED（已结束）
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
    }
    
    /**
     * 更新前自动更新时间
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}


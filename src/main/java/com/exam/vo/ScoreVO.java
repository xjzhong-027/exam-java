package com.exam.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 成绩视图对象
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScoreVO {
    
    private Long id;
    private Long examRecordId;
    private Integer totalScore;
    private Integer autoScore;
    private Integer manualScore;
    private Boolean isGraded;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


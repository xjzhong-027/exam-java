package com.exam.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 题目视图对象
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionVO {
    
    private Long id;
    private Long examId;
    private String type;
    private String content;
    private String options;
    private String correctAnswer;
    private Integer score;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


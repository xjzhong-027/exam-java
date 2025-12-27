package com.exam.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 答案视图对象
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerVO {
    
    private Long id;
    private Long examRecordId;
    private Long questionId;
    private String answerContent;
    private Boolean isCorrect;
    private Integer score;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


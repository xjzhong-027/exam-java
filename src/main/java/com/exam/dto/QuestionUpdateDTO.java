package com.exam.dto;

import lombok.Data;

/**
 * 题目更新DTO
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
public class QuestionUpdateDTO {
    
    private String content;
    private String options;
    private String correctAnswer;
    private Integer score;
}


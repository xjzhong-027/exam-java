package com.exam.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

/**
 * 题目创建DTO
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
public class QuestionCreateDTO {
    
    @NotNull(message = "考试ID不能为空")
    private Long examId;
    
    @NotBlank(message = "题目类型不能为空")
    private String type; // SINGLE_CHOICE, MULTIPLE_CHOICE, TRUE_FALSE, SHORT_ANSWER
    
    @NotBlank(message = "题目内容不能为空")
    private String content;
    
    private String options; // JSON格式，用于选择题
    
    private String correctAnswer;
    
    @NotNull(message = "分值不能为空")
    @Positive(message = "分值必须大于0")
    private Integer score;
}


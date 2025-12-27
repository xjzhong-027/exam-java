package com.exam.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 答案提交DTO
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
public class AnswerSubmitDTO {
    
    @NotNull(message = "考试记录ID不能为空")
    private Long examRecordId;
    
    @NotNull(message = "题目ID不能为空")
    private Long questionId;
    
    private String answerContent; // 答案内容
}


package com.exam.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 批量答案提交DTO
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
public class AnswerBatchSubmitDTO {
    
    @NotEmpty(message = "答案列表不能为空")
    @Valid
    private List<AnswerSubmitDTO> answers;
}


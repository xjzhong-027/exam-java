package com.exam.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.time.LocalDateTime;

/**
 * 考试创建DTO
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
public class ExamCreateDTO {
    
    @NotBlank(message = "考试标题不能为空")
    private String title;
    
    private String description;
    
    @NotNull(message = "创建者ID不能为空")
    private Long creatorId;
    
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;
    
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
    
    @NotNull(message = "考试时长不能为空")
    @Positive(message = "考试时长必须大于0")
    private Integer duration;
}


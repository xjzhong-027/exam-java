package com.exam.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 考试更新DTO
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Data
public class ExamUpdateDTO {
    
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer duration;
    private String status; // NOT_STARTED, IN_PROGRESS, ENDED
}


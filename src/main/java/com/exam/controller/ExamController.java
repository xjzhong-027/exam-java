package com.exam.controller;

import com.exam.common.BusinessException;
import com.exam.common.Result;
import com.exam.common.ResultCode;
import com.exam.dto.ExamCreateDTO;
import com.exam.dto.ExamUpdateDTO;
import com.exam.service.ExamService;
import com.exam.vo.ExamVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 考试管理控制器
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Tag(name = "考试管理", description = "考试管理相关接口")
@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
@Validated
public class ExamController {
    
    private final ExamService examService;
    
    @Operation(summary = "创建考试", description = "教师创建新考试")
    @PostMapping
    public Result<ExamVO> createExam(@Valid @RequestBody ExamCreateDTO examCreateDTO) {
        ExamVO examVO = examService.createExam(examCreateDTO);
        return Result.success("创建成功", examVO);
    }
    
    @Operation(summary = "获取考试信息", description = "根据ID获取考试信息")
    @GetMapping("/{id}")
    public Result<ExamVO> getExamById(
            @Parameter(description = "考试ID") @PathVariable Long id) {
        ExamVO examVO = examService.getExamById(id);
        return Result.success(examVO);
    }
    
    @Operation(summary = "获取所有考试列表", description = "获取系统中所有考试列表")
    @GetMapping
    public Result<List<ExamVO>> getAllExams() {
        List<ExamVO> exams = examService.getAllExams();
        return Result.success(exams);
    }
    
    @Operation(summary = "根据创建者获取考试列表", description = "获取指定创建者的所有考试")
    @GetMapping("/creator/{creatorId}")
    public Result<List<ExamVO>> getExamsByCreatorId(
            @Parameter(description = "创建者ID") @PathVariable Long creatorId) {
        List<ExamVO> exams = examService.getExamsByCreatorId(creatorId);
        return Result.success(exams);
    }
    
    @Operation(summary = "根据状态获取考试列表", description = "根据状态获取考试列表")
    @GetMapping("/status/{status}")
    public Result<List<ExamVO>> getExamsByStatus(
            @Parameter(description = "状态：NOT_STARTED/IN_PROGRESS/ENDED") @PathVariable String status) {
        List<ExamVO> exams = examService.getExamsByStatus(status);
        return Result.success(exams);
    }
    
    @Operation(summary = "更新考试信息", description = "更新指定考试的信息")
    @PutMapping("/{id}")
    public Result<ExamVO> updateExam(
            @Parameter(description = "考试ID") @PathVariable Long id,
            @Valid @RequestBody ExamUpdateDTO examUpdateDTO) {
        ExamVO examVO = examService.updateExam(id, examUpdateDTO);
        return Result.success("更新成功", examVO);
    }
    
    @Operation(summary = "更新考试状态", description = "更新指定考试的状态")
    @PutMapping("/{id}/status")
    public Result<ExamVO> updateExamStatus(
            @Parameter(description = "考试ID") @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        String status = request.get("status");
        if (status == null || status.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "状态参数不能为空");
        }
        ExamVO examVO = examService.updateExamStatus(id, status);
        return Result.success("状态更新成功", examVO);
    }
    
    @Operation(summary = "删除考试", description = "删除指定考试")
    @DeleteMapping("/{id}")
    public Result<Void> deleteExam(
            @Parameter(description = "考试ID") @PathVariable Long id) {
        examService.deleteExam(id);
        return Result.success("删除成功");
    }
}


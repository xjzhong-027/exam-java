package com.exam.controller;

import com.exam.common.Result;
import com.exam.service.ScoreService;
import com.exam.vo.ScoreVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 成绩管理控制器
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Tag(name = "成绩管理", description = "成绩管理相关接口")
@RestController
@RequestMapping("/api/scores")
@RequiredArgsConstructor
@Validated
public class ScoreController {
    
    private final ScoreService scoreService;
    
    @Operation(summary = "计算成绩", description = "自动计算考试成绩（客观题）")
    @PostMapping("/calculate/{examRecordId}")
    public Result<ScoreVO> calculateScore(
            @Parameter(description = "考试记录ID") @PathVariable Long examRecordId) {
        ScoreVO scoreVO = scoreService.calculateScore(examRecordId);
        return Result.success("成绩计算成功", scoreVO);
    }
    
    @Operation(summary = "手动评分", description = "教师对主观题进行手动评分")
    @PutMapping("/{id}/manual")
    public Result<ScoreVO> manualGrade(
            @Parameter(description = "成绩ID") @PathVariable Long id,
            @Parameter(description = "手动评分分数") @RequestParam @NotNull Integer manualScore) {
        ScoreVO scoreVO = scoreService.manualGrade(id, manualScore);
        return Result.success("手动评分成功", scoreVO);
    }
    
    @Operation(summary = "获取成绩信息", description = "根据ID获取成绩信息")
    @GetMapping("/{id}")
    public Result<ScoreVO> getScoreById(
            @Parameter(description = "成绩ID") @PathVariable Long id) {
        ScoreVO scoreVO = scoreService.getScoreById(id);
        return Result.success(scoreVO);
    }
    
    @Operation(summary = "根据考试记录获取成绩", description = "根据考试记录ID获取成绩")
    @GetMapping("/exam-record/{examRecordId}")
    public Result<ScoreVO> getScoreByExamRecordId(
            @Parameter(description = "考试记录ID") @PathVariable Long examRecordId) {
        ScoreVO scoreVO = scoreService.getScoreByExamRecordId(examRecordId);
        return Result.success(scoreVO);
    }
    
    @Operation(summary = "根据考试获取成绩列表", description = "获取指定考试的所有成绩")
    @GetMapping("/exam/{examId}")
    public Result<List<ScoreVO>> getScoresByExamId(
            @Parameter(description = "考试ID") @PathVariable Long examId) {
        List<ScoreVO> scores = scoreService.getScoresByExamId(examId);
        return Result.success(scores);
    }
    
    @Operation(summary = "获取成绩统计", description = "获取指定考试的成绩统计信息")
    @GetMapping("/exam/{examId}/statistics")
    public Result<Map<String, Object>> getScoreStatistics(
            @Parameter(description = "考试ID") @PathVariable Long examId) {
        Map<String, Object> statistics = scoreService.getScoreStatistics(examId);
        return Result.success(statistics);
    }
}


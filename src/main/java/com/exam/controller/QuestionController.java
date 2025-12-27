package com.exam.controller;

import com.exam.common.Result;
import com.exam.dto.QuestionCreateDTO;
import com.exam.dto.QuestionUpdateDTO;
import com.exam.service.QuestionService;
import com.exam.vo.QuestionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 题目管理控制器
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Tag(name = "题目管理", description = "题目管理相关接口")
@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
@Validated
public class QuestionController {
    
    private final QuestionService questionService;
    
    @Operation(summary = "创建题目", description = "教师创建新题目")
    @PostMapping
    public Result<QuestionVO> createQuestion(@Valid @RequestBody QuestionCreateDTO questionCreateDTO) {
        QuestionVO questionVO = questionService.createQuestion(questionCreateDTO);
        return Result.success("创建成功", questionVO);
    }
    
    @Operation(summary = "获取所有题目列表", description = "获取系统中所有题目列表")
    @GetMapping
    public Result<List<QuestionVO>> getAllQuestions() {
        List<QuestionVO> questions = questionService.getAllQuestions();
        return Result.success(questions);
    }
    
    @Operation(summary = "获取题目信息", description = "根据ID获取题目信息")
    @GetMapping("/{id}")
    public Result<QuestionVO> getQuestionById(
            @Parameter(description = "题目ID") @PathVariable Long id) {
        QuestionVO questionVO = questionService.getQuestionById(id);
        return Result.success(questionVO);
    }
    
    @Operation(summary = "根据考试ID获取题目列表", description = "获取指定考试的所有题目")
    @GetMapping("/exam/{examId}")
    public Result<List<QuestionVO>> getQuestionsByExamId(
            @Parameter(description = "考试ID") @PathVariable Long examId) {
        List<QuestionVO> questions = questionService.getQuestionsByExamId(examId);
        return Result.success(questions);
    }
    
    @Operation(summary = "根据考试ID和类型获取题目列表", description = "获取指定考试和类型的题目列表")
    @GetMapping("/exam/{examId}/type/{type}")
    public Result<List<QuestionVO>> getQuestionsByExamIdAndType(
            @Parameter(description = "考试ID") @PathVariable Long examId,
            @Parameter(description = "题目类型") @PathVariable String type) {
        List<QuestionVO> questions = questionService.getQuestionsByExamIdAndType(examId, type);
        return Result.success(questions);
    }
    
    @Operation(summary = "更新题目信息", description = "更新指定题目的信息")
    @PutMapping("/{id}")
    public Result<QuestionVO> updateQuestion(
            @Parameter(description = "题目ID") @PathVariable Long id,
            @Valid @RequestBody QuestionUpdateDTO questionUpdateDTO) {
        QuestionVO questionVO = questionService.updateQuestion(id, questionUpdateDTO);
        return Result.success("更新成功", questionVO);
    }
    
    @Operation(summary = "删除题目", description = "删除指定题目")
    @DeleteMapping("/{id}")
    public Result<Void> deleteQuestion(
            @Parameter(description = "题目ID") @PathVariable Long id) {
        questionService.deleteQuestion(id);
        return Result.success("删除成功");
    }
}


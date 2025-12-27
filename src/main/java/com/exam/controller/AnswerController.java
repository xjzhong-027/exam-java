package com.exam.controller;

import com.exam.common.BusinessException;
import com.exam.common.Result;
import com.exam.common.ResultCode;
import com.exam.dto.AnswerBatchSubmitDTO;
import com.exam.dto.AnswerSubmitDTO;
import com.exam.service.AnswerService;
import com.exam.vo.AnswerVO;
import com.exam.vo.ExamRecordVO;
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
 * 答题控制器
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Tag(name = "答题管理", description = "答题相关接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class AnswerController {
    
    private final AnswerService answerService;
    
    @Operation(summary = "参加考试", description = "学生参加考试，创建考试记录")
    @PostMapping("/exams/{examId}/participate")
    public Result<ExamRecordVO> participateExam(
            @Parameter(description = "考试ID") @PathVariable Long examId,
            @RequestBody Map<String, Long> request) {
        Long studentId = request.get("studentId");
        if (studentId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "学生ID不能为空");
        }
        ExamRecordVO examRecordVO = answerService.participateExam(examId, studentId);
        return Result.success("参加考试成功", examRecordVO);
    }
    
    @Operation(summary = "提交答案", description = "提交单个题目的答案")
    @PostMapping("/answers")
    public Result<AnswerVO> submitAnswer(@Valid @RequestBody AnswerSubmitDTO answerSubmitDTO) {
        AnswerVO answerVO = answerService.submitAnswer(answerSubmitDTO);
        return Result.success("答案提交成功", answerVO);
    }
    
    @Operation(summary = "批量提交答案", description = "批量提交多个题目的答案")
    @PostMapping("/answers/batch")
    public Result<List<AnswerVO>> batchSubmitAnswers(@Valid @RequestBody AnswerBatchSubmitDTO answerBatchSubmitDTO) {
        List<AnswerVO> answers = answerService.batchSubmitAnswers(answerBatchSubmitDTO);
        return Result.success("答案批量提交成功", answers);
    }
    
    @Operation(summary = "提交考试", description = "完成答题，提交考试")
    @PostMapping("/exam-records/{examRecordId}/submit")
    public Result<ExamRecordVO> submitExam(
            @Parameter(description = "考试记录ID") @PathVariable Long examRecordId) {
        ExamRecordVO examRecordVO = answerService.submitExam(examRecordId);
        return Result.success("考试提交成功", examRecordVO);
    }
    
    @Operation(summary = "获取答案列表", description = "根据考试记录ID获取所有答案")
    @GetMapping("/answers")
    public Result<List<AnswerVO>> getAnswersByExamRecordId(
            @Parameter(description = "考试记录ID") @RequestParam Long examRecordId) {
        List<AnswerVO> answers = answerService.getAnswersByExamRecordId(examRecordId);
        return Result.success(answers);
    }
    
    @Operation(summary = "获取答案信息", description = "根据ID获取答案信息")
    @GetMapping("/answers/{id}")
    public Result<AnswerVO> getAnswerById(
            @Parameter(description = "答案ID") @PathVariable Long id) {
        AnswerVO answerVO = answerService.getAnswerById(id);
        return Result.success(answerVO);
    }
    
    @Operation(summary = "获取考试记录", description = "根据ID获取考试记录信息")
    @GetMapping("/exam-records/{examRecordId}")
    public Result<ExamRecordVO> getExamRecordById(
            @Parameter(description = "考试记录ID") @PathVariable Long examRecordId) {
        ExamRecordVO examRecordVO = answerService.getExamRecordById(examRecordId);
        return Result.success(examRecordVO);
    }
}


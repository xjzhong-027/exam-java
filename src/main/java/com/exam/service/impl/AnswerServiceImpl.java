package com.exam.service.impl;

import com.exam.common.BusinessException;
import com.exam.common.ResultCode;
import com.exam.dto.AnswerBatchSubmitDTO;
import com.exam.dto.AnswerSubmitDTO;
import com.exam.entity.Answer;
import com.exam.entity.Exam;
import com.exam.entity.ExamRecord;
import com.exam.entity.Question;
import com.exam.repository.AnswerRepository;
import com.exam.repository.ExamRecordRepository;
import com.exam.repository.ExamRepository;
import com.exam.repository.QuestionRepository;
import com.exam.service.AnswerService;
import com.exam.vo.AnswerVO;
import com.exam.vo.ExamRecordVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 答题服务实现类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnswerServiceImpl implements AnswerService {
    
    private final ExamRecordRepository examRecordRepository;
    private final AnswerRepository answerRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    
    @Override
    @Transactional
    public ExamRecordVO participateExam(Long examId, Long studentId) {
        log.info("学生参加考试，考试ID：{}，学生ID：{}", examId, studentId);
        
        // 验证考试是否存在
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new BusinessException(ResultCode.EXAM_NOT_FOUND));
        
        // 检查是否已经参加过
        ExamRecord existingRecord = examRecordRepository
                .findByExamIdAndStudentId(examId, studentId)
                .orElse(null);
        
        if (existingRecord != null) {
            if ("SUBMITTED".equals(existingRecord.getStatus())) {
                throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该考试已经提交，不能重复参加");
            }
            // 如果已有进行中的记录，直接返回
            return convertExamRecordToVO(existingRecord);
        }
        
        // 创建新的考试记录
        ExamRecord examRecord = ExamRecord.builder()
                .examId(examId)
                .studentId(studentId)
                .status("IN_PROGRESS")
                .build();
        
        ExamRecord savedRecord = examRecordRepository.save(examRecord);
        log.info("考试记录创建成功，ID：{}", savedRecord.getId());
        
        return convertExamRecordToVO(savedRecord);
    }
    
    @Override
    @Transactional
    public AnswerVO submitAnswer(AnswerSubmitDTO answerSubmitDTO) {
        log.info("提交答案，考试记录ID：{}，题目ID：{}", 
                answerSubmitDTO.getExamRecordId(), answerSubmitDTO.getQuestionId());
        
        // 验证考试记录是否存在
        ExamRecord examRecord = examRecordRepository.findById(answerSubmitDTO.getExamRecordId())
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND.getCode(), "考试记录不存在"));
        
        if ("SUBMITTED".equals(examRecord.getStatus())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "考试已提交，不能修改答案");
        }
        
        // 验证题目是否存在
        Question question = questionRepository.findById(answerSubmitDTO.getQuestionId())
                .orElseThrow(() -> new BusinessException(ResultCode.QUESTION_NOT_FOUND));
        
        // 检查是否已有答案
        Answer existingAnswer = answerRepository
                .findByExamRecordIdAndQuestionId(answerSubmitDTO.getExamRecordId(), answerSubmitDTO.getQuestionId())
                .orElse(null);
        
        Answer answer;
        if (existingAnswer != null) {
            // 更新已有答案
            existingAnswer.setAnswerContent(answerSubmitDTO.getAnswerContent());
            answer = answerRepository.save(existingAnswer);
        } else {
            // 创建新答案
            answer = Answer.builder()
                    .examRecordId(answerSubmitDTO.getExamRecordId())
                    .questionId(answerSubmitDTO.getQuestionId())
                    .answerContent(answerSubmitDTO.getAnswerContent())
                    .build();
            answer = answerRepository.save(answer);
        }
        
        log.info("答案提交成功，ID：{}", answer.getId());
        return convertAnswerToVO(answer);
    }
    
    @Override
    @Transactional
    public List<AnswerVO> batchSubmitAnswers(AnswerBatchSubmitDTO answerBatchSubmitDTO) {
        log.info("批量提交答案，数量：{}", answerBatchSubmitDTO.getAnswers().size());
        
        return answerBatchSubmitDTO.getAnswers().stream()
                .map(this::submitAnswer)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public ExamRecordVO submitExam(Long examRecordId) {
        log.info("提交考试，考试记录ID：{}", examRecordId);
        
        ExamRecord examRecord = examRecordRepository.findById(examRecordId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND.getCode(), "考试记录不存在"));
        
        if ("SUBMITTED".equals(examRecord.getStatus())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "考试已经提交");
        }
        
        examRecord.setStatus("SUBMITTED");
        examRecord.setSubmitTime(LocalDateTime.now());
        
        ExamRecord savedRecord = examRecordRepository.save(examRecord);
        log.info("考试提交成功，ID：{}", examRecordId);
        
        return convertExamRecordToVO(savedRecord);
    }
    
    @Override
    public List<AnswerVO> getAnswersByExamRecordId(Long examRecordId) {
        List<Answer> answers = answerRepository.findByExamRecordId(examRecordId);
        return answers.stream()
                .map(this::convertAnswerToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public AnswerVO getAnswerById(Long id) {
        Answer answer = answerRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND.getCode(), "答案不存在"));
        return convertAnswerToVO(answer);
    }
    
    @Override
    public ExamRecordVO getExamRecordById(Long examRecordId) {
        ExamRecord examRecord = examRecordRepository.findById(examRecordId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND.getCode(), "考试记录不存在"));
        return convertExamRecordToVO(examRecord);
    }
    
    /**
     * 转换为AnswerVO
     */
    private AnswerVO convertAnswerToVO(Answer answer) {
        return AnswerVO.builder()
                .id(answer.getId())
                .examRecordId(answer.getExamRecordId())
                .questionId(answer.getQuestionId())
                .answerContent(answer.getAnswerContent())
                .isCorrect(answer.getIsCorrect())
                .score(answer.getScore())
                .createdAt(answer.getCreatedAt())
                .updatedAt(answer.getUpdatedAt())
                .build();
    }
    
    /**
     * 转换为ExamRecordVO
     */
    private ExamRecordVO convertExamRecordToVO(ExamRecord examRecord) {
        return ExamRecordVO.builder()
                .id(examRecord.getId())
                .examId(examRecord.getExamId())
                .studentId(examRecord.getStudentId())
                .startTime(examRecord.getStartTime())
                .submitTime(examRecord.getSubmitTime())
                .status(examRecord.getStatus())
                .createdAt(examRecord.getCreatedAt())
                .updatedAt(examRecord.getUpdatedAt())
                .build();
    }
}


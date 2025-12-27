package com.exam.service.impl;

import com.exam.common.BusinessException;
import com.exam.common.ResultCode;
import com.exam.dto.QuestionCreateDTO;
import com.exam.dto.QuestionUpdateDTO;
import com.exam.entity.Question;
import com.exam.repository.ExamRepository;
import com.exam.repository.QuestionRepository;
import com.exam.service.QuestionService;
import com.exam.vo.QuestionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 题目服务实现类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {
    
    private final QuestionRepository questionRepository;
    private final ExamRepository examRepository;
    
    @Override
    @Transactional
    public QuestionVO createQuestion(QuestionCreateDTO questionCreateDTO) {
        log.info("创建题目，考试ID：{}，类型：{}", questionCreateDTO.getExamId(), questionCreateDTO.getType());
        
        // 验证考试是否存在
        if (!examRepository.existsById(questionCreateDTO.getExamId())) {
            throw new BusinessException(ResultCode.EXAM_NOT_FOUND);
        }
        
        // 验证题目类型
        String type = questionCreateDTO.getType();
        if (!"SINGLE_CHOICE".equals(type) && !"MULTIPLE_CHOICE".equals(type) 
                && !"TRUE_FALSE".equals(type) && !"SHORT_ANSWER".equals(type)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "题目类型参数错误");
        }
        
        Question question = Question.builder()
                .examId(questionCreateDTO.getExamId())
                .type(questionCreateDTO.getType())
                .content(questionCreateDTO.getContent())
                .options(questionCreateDTO.getOptions())
                .correctAnswer(questionCreateDTO.getCorrectAnswer())
                .score(questionCreateDTO.getScore())
                .build();
        
        Question savedQuestion = questionRepository.save(question);
        log.info("题目创建成功，ID：{}", savedQuestion.getId());
        
        return convertToVO(savedQuestion);
    }
    
    @Override
    public List<QuestionVO> getAllQuestions() {
        List<Question> questions = questionRepository.findAll();
        return questions.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public QuestionVO getQuestionById(Long id) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.QUESTION_NOT_FOUND));
        return convertToVO(question);
    }
    
    @Override
    public List<QuestionVO> getQuestionsByExamId(Long examId) {
        List<Question> questions = questionRepository.findByExamId(examId);
        return questions.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<QuestionVO> getQuestionsByExamIdAndType(Long examId, String type) {
        List<Question> questions = questionRepository.findByExamIdAndType(examId, type);
        return questions.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public QuestionVO updateQuestion(Long id, QuestionUpdateDTO questionUpdateDTO) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.QUESTION_NOT_FOUND));
        
        if (questionUpdateDTO.getContent() != null) {
            question.setContent(questionUpdateDTO.getContent());
        }
        if (questionUpdateDTO.getOptions() != null) {
            question.setOptions(questionUpdateDTO.getOptions());
        }
        if (questionUpdateDTO.getCorrectAnswer() != null) {
            question.setCorrectAnswer(questionUpdateDTO.getCorrectAnswer());
        }
        if (questionUpdateDTO.getScore() != null) {
            question.setScore(questionUpdateDTO.getScore());
        }
        
        Question updatedQuestion = questionRepository.save(question);
        log.info("题目信息更新成功，ID：{}", id);
        
        return convertToVO(updatedQuestion);
    }
    
    @Override
    @Transactional
    public void deleteQuestion(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new BusinessException(ResultCode.QUESTION_NOT_FOUND);
        }
        questionRepository.deleteById(id);
        log.info("题目删除成功，ID：{}", id);
    }
    
    /**
     * 转换为VO对象
     */
    private QuestionVO convertToVO(Question question) {
        return QuestionVO.builder()
                .id(question.getId())
                .examId(question.getExamId())
                .type(question.getType())
                .content(question.getContent())
                .options(question.getOptions())
                .correctAnswer(question.getCorrectAnswer())
                .score(question.getScore())
                .createdAt(question.getCreatedAt())
                .updatedAt(question.getUpdatedAt())
                .build();
    }
}


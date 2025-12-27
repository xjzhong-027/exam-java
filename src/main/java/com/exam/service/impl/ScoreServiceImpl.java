package com.exam.service.impl;

import com.exam.common.BusinessException;
import com.exam.common.ResultCode;
import com.exam.entity.Answer;
import com.exam.entity.ExamRecord;
import com.exam.entity.Question;
import com.exam.entity.Score;
import com.exam.repository.AnswerRepository;
import com.exam.repository.ExamRecordRepository;
import com.exam.repository.QuestionRepository;
import com.exam.repository.ScoreRepository;
import com.exam.service.ScoreService;
import com.exam.vo.ScoreVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 成绩服务实现类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreServiceImpl implements ScoreService {
    
    private final ScoreRepository scoreRepository;
    private final ExamRecordRepository examRecordRepository;
    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    
    @Override
    @Transactional
    public ScoreVO calculateScore(Long examRecordId) {
        log.info("计算成绩，考试记录ID：{}", examRecordId);
        
        // 验证考试记录是否存在且已提交
        ExamRecord examRecord = examRecordRepository.findById(examRecordId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND.getCode(), "考试记录不存在"));
        
        if (!"SUBMITTED".equals(examRecord.getStatus())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "考试尚未提交，不能计算成绩");
        }
        
        // 检查是否已有成绩记录
        Score existingScore = scoreRepository.findByExamRecordId(examRecordId).orElse(null);
        if (existingScore != null && existingScore.getIsGraded()) {
            log.info("成绩已计算，直接返回，ID：{}", existingScore.getId());
            return convertToVO(existingScore);
        }
        
        // 获取所有答案
        List<Answer> answers = answerRepository.findByExamRecordId(examRecordId);
        
        // 检查考试中是否有主观题（简答题）
        List<Question> allQuestions = questionRepository.findByExamId(examRecord.getExamId());
        boolean hasShortAnswer = allQuestions.stream()
                .anyMatch(q -> "SHORT_ANSWER".equals(q.getType()));
        
        // 自动评分（客观题）
        int autoScore = 0;
        for (Answer answer : answers) {
            Question question = questionRepository.findById(answer.getQuestionId())
                    .orElse(null);
            
            if (question == null) {
                continue;
            }
            
            // 只对客观题进行自动评分
            String questionType = question.getType();
            if ("SINGLE_CHOICE".equals(questionType) 
                    || "MULTIPLE_CHOICE".equals(questionType) 
                    || "TRUE_FALSE".equals(questionType)) {
                
                // 判断答案是否正确
                boolean isCorrect = checkAnswer(question, answer.getAnswerContent());
                answer.setIsCorrect(isCorrect);
                
                if (isCorrect) {
                    answer.setScore(question.getScore());
                    autoScore += question.getScore();
                } else {
                    answer.setScore(0);
                }
                
                answerRepository.save(answer);
            }
        }
        
        // 创建或更新成绩记录
        // 如果考试中没有主观题，自动评分完成后isGraded应该为true
        // 如果有主观题，需要等手动评分完成后才设置为true
        boolean isGraded = !hasShortAnswer;
        
        Score score;
        if (existingScore != null) {
            score = existingScore;
            score.setAutoScore(autoScore);
            score.setTotalScore(autoScore + (score.getManualScore() != null ? score.getManualScore() : 0));
            // 如果没有主观题，或者已经有手动评分，则设置为已评分
            if (!hasShortAnswer || score.getManualScore() != null) {
                score.setIsGraded(true);
            }
        } else {
            score = Score.builder()
                    .examRecordId(examRecordId)
                    .autoScore(autoScore)
                    .totalScore(autoScore)
                    .isGraded(isGraded)
                    .build();
        }
        
        Score savedScore = scoreRepository.save(score);
        log.info("成绩计算成功，ID：{}，自动评分：{}", savedScore.getId(), autoScore);
        
        return convertToVO(savedScore);
    }
    
    @Override
    @Transactional
    public ScoreVO manualGrade(Long scoreId, Integer manualScore) {
        log.info("手动评分，成绩ID：{}，分数：{}", scoreId, manualScore);
        
        Score score = scoreRepository.findById(scoreId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND.getCode(), "成绩记录不存在"));
        
        if (manualScore < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "分数不能为负数");
        }
        
        score.setManualScore(manualScore);
        score.setTotalScore(score.getAutoScore() + manualScore);
        score.setIsGraded(true);
        
        Score savedScore = scoreRepository.save(score);
        log.info("手动评分成功，ID：{}", scoreId);
        
        return convertToVO(savedScore);
    }
    
    @Override
    public ScoreVO getScoreById(Long id) {
        Score score = scoreRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND.getCode(), "成绩记录不存在"));
        return convertToVO(score);
    }
    
    @Override
    public ScoreVO getScoreByExamRecordId(Long examRecordId) {
        Score score = scoreRepository.findByExamRecordId(examRecordId)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND.getCode(), "成绩记录不存在"));
        return convertToVO(score);
    }
    
    @Override
    public List<ScoreVO> getScoresByExamId(Long examId) {
        // 通过考试记录查询成绩
        List<ExamRecord> examRecords = examRecordRepository.findByExamId(examId);
        
        return examRecords.stream()
                .map(record -> scoreRepository.findByExamRecordId(record.getId()))
                .filter(score -> score.isPresent())
                .map(score -> convertToVO(score.get()))
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getScoreStatistics(Long examId) {
        List<ScoreVO> scores = getScoresByExamId(examId);
        
        if (scores.isEmpty()) {
            Map<String, Object> emptyStats = new HashMap<>();
            emptyStats.put("totalCount", 0);
            emptyStats.put("averageScore", 0);
            emptyStats.put("maxScore", 0);
            emptyStats.put("minScore", 0);
            return emptyStats;
        }
        
        int totalCount = scores.size();
        double averageScore = scores.stream()
                .mapToInt(ScoreVO::getTotalScore)
                .average()
                .orElse(0.0);
        int maxScore = scores.stream()
                .mapToInt(ScoreVO::getTotalScore)
                .max()
                .orElse(0);
        int minScore = scores.stream()
                .mapToInt(ScoreVO::getTotalScore)
                .min()
                .orElse(0);
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalCount", totalCount);
        statistics.put("averageScore", Math.round(averageScore * 100.0) / 100.0);
        statistics.put("maxScore", maxScore);
        statistics.put("minScore", minScore);
        
        return statistics;
    }
    
    /**
     * 检查答案是否正确
     */
    private boolean checkAnswer(Question question, String answerContent) {
        if (answerContent == null || question.getCorrectAnswer() == null) {
            return false;
        }
        
        String correctAnswer = question.getCorrectAnswer().trim();
        String userAnswer = answerContent.trim();
        
        // 对于多选题，需要比较答案集合
        if ("MULTIPLE_CHOICE".equals(question.getType())) {
            // 简单比较，实际应该解析JSON或排序后比较
            return correctAnswer.equalsIgnoreCase(userAnswer);
        }
        
        return correctAnswer.equalsIgnoreCase(userAnswer);
    }
    
    /**
     * 转换为VO对象
     */
    private ScoreVO convertToVO(Score score) {
        return ScoreVO.builder()
                .id(score.getId())
                .examRecordId(score.getExamRecordId())
                .totalScore(score.getTotalScore())
                .autoScore(score.getAutoScore())
                .manualScore(score.getManualScore())
                .isGraded(score.getIsGraded())
                .createdAt(score.getCreatedAt())
                .updatedAt(score.getUpdatedAt())
                .build();
    }
}


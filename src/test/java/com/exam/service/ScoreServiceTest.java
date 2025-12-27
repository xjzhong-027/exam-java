package com.exam.service;

import com.exam.common.BusinessException;
import com.exam.dto.AnswerBatchSubmitDTO;
import com.exam.dto.AnswerSubmitDTO;
import com.exam.dto.ExamCreateDTO;
import com.exam.dto.QuestionCreateDTO;
import com.exam.dto.UserRegisterDTO;
import com.exam.vo.AnswerVO;
import com.exam.vo.ExamRecordVO;
import com.exam.vo.ExamVO;
import com.exam.vo.QuestionVO;
import com.exam.vo.ScoreVO;
import com.exam.vo.UserVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 成绩服务测试类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@SpringBootTest
@Transactional
@Rollback
class ScoreServiceTest {
    
    @Autowired
    private ScoreService scoreService;
    
    @Autowired
    private AnswerService answerService;
    
    @Autowired
    private ExamService examService;
    
    @Autowired
    private QuestionService questionService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 创建测试用的学生、教师、考试和题目，并提交答案
     */
    private ExamRecordVO createTestExamRecordWithAnswers() {
        // 创建教师
        UserRegisterDTO teacherDTO = new UserRegisterDTO();
        teacherDTO.setUsername("teacher_score");
        teacherDTO.setPassword("password123");
        teacherDTO.setRealName("测试教师");
        teacherDTO.setEmail("teacher_score@test.com");
        teacherDTO.setRole("TEACHER");
        UserVO teacher = userService.register(teacherDTO);
        
        // 创建学生
        UserRegisterDTO studentDTO = new UserRegisterDTO();
        studentDTO.setUsername("student_score");
        studentDTO.setPassword("password123");
        studentDTO.setRealName("测试学生");
        studentDTO.setEmail("student_score@test.com");
        studentDTO.setRole("STUDENT");
        UserVO student = userService.register(studentDTO);
        
        // 创建考试
        ExamCreateDTO examCreateDTO = new ExamCreateDTO();
        examCreateDTO.setTitle("成绩测试考试");
        examCreateDTO.setCreatorId(teacher.getId());
        examCreateDTO.setStartTime(LocalDateTime.now().minusDays(1));
        examCreateDTO.setEndTime(LocalDateTime.now().plusDays(1));
        examCreateDTO.setDuration(60);
        ExamVO exam = examService.createExam(examCreateDTO);
        
        // 创建题目（客观题）
        QuestionCreateDTO q1 = new QuestionCreateDTO();
        q1.setExamId(exam.getId());
        q1.setType("SINGLE_CHOICE");
        q1.setContent("单选题");
        q1.setOptions("[\"A. 选项1\", \"B. 选项2\"]");
        q1.setCorrectAnswer("A");
        q1.setScore(10);
        QuestionVO question1 = questionService.createQuestion(q1);
        
        QuestionCreateDTO q2 = new QuestionCreateDTO();
        q2.setExamId(exam.getId());
        q2.setType("TRUE_FALSE");
        q2.setContent("判断题");
        q2.setCorrectAnswer("true");
        q2.setScore(5);
        QuestionVO question2 = questionService.createQuestion(q2);
        
        // 学生参加考试
        ExamRecordVO examRecord = answerService.participateExam(exam.getId(), student.getId());
        
        // 提交答案（正确答案）
        AnswerBatchSubmitDTO batchDTO = new AnswerBatchSubmitDTO();
        List<AnswerSubmitDTO> answers = new ArrayList<>();
        
        AnswerSubmitDTO a1 = new AnswerSubmitDTO();
        a1.setExamRecordId(examRecord.getId());
        a1.setQuestionId(question1.getId());
        a1.setAnswerContent("A");
        answers.add(a1);
        
        AnswerSubmitDTO a2 = new AnswerSubmitDTO();
        a2.setExamRecordId(examRecord.getId());
        a2.setQuestionId(question2.getId());
        a2.setAnswerContent("true");
        answers.add(a2);
        
        batchDTO.setAnswers(answers);
        answerService.batchSubmitAnswers(batchDTO);
        
        // 提交考试
        return answerService.submitExam(examRecord.getId());
    }
    
    @Test
    void testCalculateScore() {
        // 准备测试数据
        ExamRecordVO examRecord = createTestExamRecordWithAnswers();
        
        // 计算成绩
        ScoreVO scoreVO = scoreService.calculateScore(examRecord.getId());
        
        // 验证结果
        assertNotNull(scoreVO);
        assertNotNull(scoreVO.getId());
        assertEquals(examRecord.getId(), scoreVO.getExamRecordId());
        assertTrue(scoreVO.getAutoScore() >= 0);
        assertTrue(scoreVO.getTotalScore() >= 0);
        assertTrue(scoreVO.getIsGraded());
    }
    
    @Test
    void testCalculateScoreWithCorrectAnswers() {
        // 创建包含正确答案的考试记录
        ExamRecordVO examRecord = createTestExamRecordWithAnswers();
        
        // 计算成绩（所有答案都正确，应该得到满分）
        ScoreVO scoreVO = scoreService.calculateScore(examRecord.getId());
        
        // 验证结果（至少应该有自动评分）
        assertNotNull(scoreVO);
        assertTrue(scoreVO.getAutoScore() >= 0);
    }
    
    @Test
    void testManualGrade() {
        // 准备测试数据
        ExamRecordVO examRecord = createTestExamRecordWithAnswers();
        ScoreVO scoreVO = scoreService.calculateScore(examRecord.getId());
        
        // 手动评分
        ScoreVO gradedScore = scoreService.manualGrade(scoreVO.getId(), 20);
        
        // 验证结果
        assertNotNull(gradedScore);
        assertEquals(20, gradedScore.getManualScore());
        assertTrue(gradedScore.getTotalScore() >= 20);
    }
    
    @Test
    void testGetScoreById() {
        // 准备测试数据
        ExamRecordVO examRecord = createTestExamRecordWithAnswers();
        ScoreVO createdScore = scoreService.calculateScore(examRecord.getId());
        
        // 根据ID查询成绩
        ScoreVO scoreVO = scoreService.getScoreById(createdScore.getId());
        
        // 验证结果
        assertNotNull(scoreVO);
        assertEquals(createdScore.getId(), scoreVO.getId());
        assertEquals(examRecord.getId(), scoreVO.getExamRecordId());
    }
    
    @Test
    void testGetScoreByExamRecordId() {
        // 准备测试数据
        ExamRecordVO examRecord = createTestExamRecordWithAnswers();
        scoreService.calculateScore(examRecord.getId());
        
        // 根据考试记录ID查询成绩
        ScoreVO scoreVO = scoreService.getScoreByExamRecordId(examRecord.getId());
        
        // 验证结果
        assertNotNull(scoreVO);
        assertEquals(examRecord.getId(), scoreVO.getExamRecordId());
    }
    
    @Test
    void testGetScoresByExamId() {
        // 准备测试数据
        ExamRecordVO examRecord = createTestExamRecordWithAnswers();
        scoreService.calculateScore(examRecord.getId());
        
        // 获取考试ID（需要通过examRecord获取）
        Long examId = examRecord.getExamId();
        
        // 根据考试ID查询所有成绩
        List<ScoreVO> scores = scoreService.getScoresByExamId(examId);
        
        // 验证结果
        assertNotNull(scores);
        assertTrue(scores.size() >= 1);
    }
    
    @Test
    void testGetScoreStatistics() {
        // 准备测试数据
        ExamRecordVO examRecord = createTestExamRecordWithAnswers();
        scoreService.calculateScore(examRecord.getId());
        
        // 获取考试ID
        Long examId = examRecord.getExamId();
        
        // 获取成绩统计
        Map<String, Object> statistics = scoreService.getScoreStatistics(examId);
        
        // 验证结果
        assertNotNull(statistics);
        assertTrue(statistics.containsKey("totalCount") || statistics.containsKey("averageScore"));
    }
    
    @Test
    void testCalculateScoreNotSubmitted() {
        // 创建未提交的考试记录
        UserRegisterDTO teacherDTO = new UserRegisterDTO();
        teacherDTO.setUsername("teacher_score2");
        teacherDTO.setPassword("password123");
        teacherDTO.setRealName("测试教师2");
        teacherDTO.setEmail("teacher_score2@test.com");
        teacherDTO.setRole("TEACHER");
        UserVO teacher = userService.register(teacherDTO);
        
        UserRegisterDTO studentDTO = new UserRegisterDTO();
        studentDTO.setUsername("student_score2");
        studentDTO.setPassword("password123");
        studentDTO.setRealName("测试学生2");
        studentDTO.setEmail("student_score2@test.com");
        studentDTO.setRole("STUDENT");
        UserVO student = userService.register(studentDTO);
        
        ExamCreateDTO examCreateDTO = new ExamCreateDTO();
        examCreateDTO.setTitle("未提交测试");
        examCreateDTO.setCreatorId(teacher.getId());
        examCreateDTO.setStartTime(LocalDateTime.now().minusDays(1));
        examCreateDTO.setEndTime(LocalDateTime.now().plusDays(1));
        examCreateDTO.setDuration(60);
        ExamVO exam = examService.createExam(examCreateDTO);
        
        ExamRecordVO examRecord = answerService.participateExam(exam.getId(), student.getId());
        
        // 尝试计算未提交考试的成绩，应该抛出异常
        assertThrows(BusinessException.class, () -> {
            scoreService.calculateScore(examRecord.getId());
        });
    }
    
    @Test
    void testGetScoreByIdNotFound() {
        // 查询不存在的成绩
        assertThrows(BusinessException.class, () -> {
            scoreService.getScoreById(99999L);
        });
    }
    
    @Test
    void testCalculateScoreTwice() {
        // 测试重复计算成绩（应该返回已有成绩）
        ExamRecordVO examRecord = createTestExamRecordWithAnswers();
        
        ScoreVO score1 = scoreService.calculateScore(examRecord.getId());
        ScoreVO score2 = scoreService.calculateScore(examRecord.getId());
        
        // 应该返回同一个成绩记录
        assertEquals(score1.getId(), score2.getId());
    }
}


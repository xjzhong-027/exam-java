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
import com.exam.vo.UserVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 答题服务测试类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@SpringBootTest
@Transactional
@Rollback
class AnswerServiceTest {
    
    @Autowired
    private AnswerService answerService;
    
    @Autowired
    private ExamService examService;
    
    @Autowired
    private QuestionService questionService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 创建测试用的学生、教师和考试
     */
    private UserVO createTestStudent() {
        UserRegisterDTO studentDTO = new UserRegisterDTO();
        studentDTO.setUsername("student_answer");
        studentDTO.setPassword("password123");
        studentDTO.setRealName("测试学生");
        studentDTO.setEmail("student@test.com");
        studentDTO.setRole("STUDENT");
        return userService.register(studentDTO);
    }
    
    private ExamVO createTestExamWithQuestions() {
        // 创建教师
        UserRegisterDTO teacherDTO = new UserRegisterDTO();
        teacherDTO.setUsername("teacher_answer");
        teacherDTO.setPassword("password123");
        teacherDTO.setRealName("测试教师");
        teacherDTO.setEmail("teacher_answer@test.com");
        teacherDTO.setRole("TEACHER");
        UserVO teacher = userService.register(teacherDTO);
        
        // 创建考试
        ExamCreateDTO examCreateDTO = new ExamCreateDTO();
        examCreateDTO.setTitle("答题测试考试");
        examCreateDTO.setCreatorId(teacher.getId());
        examCreateDTO.setStartTime(LocalDateTime.now().minusDays(1));
        examCreateDTO.setEndTime(LocalDateTime.now().plusDays(1));
        examCreateDTO.setDuration(60);
        ExamVO exam = examService.createExam(examCreateDTO);
        
        // 创建题目
        QuestionCreateDTO q1 = new QuestionCreateDTO();
        q1.setExamId(exam.getId());
        q1.setType("SINGLE_CHOICE");
        q1.setContent("题目1");
        q1.setOptions("[\"A. 选项1\", \"B. 选项2\"]");
        q1.setCorrectAnswer("A");
        q1.setScore(10);
        questionService.createQuestion(q1);
        
        QuestionCreateDTO q2 = new QuestionCreateDTO();
        q2.setExamId(exam.getId());
        q2.setType("TRUE_FALSE");
        q2.setContent("题目2");
        q2.setCorrectAnswer("true");
        q2.setScore(5);
        questionService.createQuestion(q2);
        
        return exam;
    }
    
    @Test
    void testParticipateExam() {
        // 准备测试数据
        UserVO student = createTestStudent();
        ExamVO exam = createTestExamWithQuestions();
        
        // 执行参加考试
        ExamRecordVO examRecord = answerService.participateExam(exam.getId(), student.getId());
        
        // 验证结果
        assertNotNull(examRecord);
        assertNotNull(examRecord.getId());
        assertEquals(exam.getId(), examRecord.getExamId());
        assertEquals(student.getId(), examRecord.getStudentId());
        assertEquals("IN_PROGRESS", examRecord.getStatus());
    }
    
    @Test
    void testSubmitAnswer() {
        // 准备测试数据
        UserVO student = createTestStudent();
        ExamVO exam = createTestExamWithQuestions();
        ExamRecordVO examRecord = answerService.participateExam(exam.getId(), student.getId());
        
        // 获取题目
        List<QuestionVO> questions = questionService.getQuestionsByExamId(exam.getId());
        assertTrue(questions.size() > 0);
        QuestionVO question = questions.get(0);
        
        // 提交答案
        AnswerSubmitDTO answerSubmitDTO = new AnswerSubmitDTO();
        answerSubmitDTO.setExamRecordId(examRecord.getId());
        answerSubmitDTO.setQuestionId(question.getId());
        answerSubmitDTO.setAnswerContent("A");
        
        AnswerVO answerVO = answerService.submitAnswer(answerSubmitDTO);
        
        // 验证结果
        assertNotNull(answerVO);
        assertNotNull(answerVO.getId());
        assertEquals(examRecord.getId(), answerVO.getExamRecordId());
        assertEquals(question.getId(), answerVO.getQuestionId());
        assertEquals("A", answerVO.getAnswerContent());
    }
    
    @Test
    void testBatchSubmitAnswers() {
        // 准备测试数据
        UserVO student = createTestStudent();
        ExamVO exam = createTestExamWithQuestions();
        ExamRecordVO examRecord = answerService.participateExam(exam.getId(), student.getId());
        
        // 获取题目
        List<QuestionVO> questions = questionService.getQuestionsByExamId(exam.getId());
        assertTrue(questions.size() >= 2);
        
        // 批量提交答案
        AnswerBatchSubmitDTO batchDTO = new AnswerBatchSubmitDTO();
        List<AnswerSubmitDTO> answers = new ArrayList<>();
        
        AnswerSubmitDTO a1 = new AnswerSubmitDTO();
        a1.setExamRecordId(examRecord.getId());
        a1.setQuestionId(questions.get(0).getId());
        a1.setAnswerContent("A");
        answers.add(a1);
        
        AnswerSubmitDTO a2 = new AnswerSubmitDTO();
        a2.setExamRecordId(examRecord.getId());
        a2.setQuestionId(questions.get(1).getId());
        a2.setAnswerContent("true");
        answers.add(a2);
        
        batchDTO.setAnswers(answers);
        
        List<AnswerVO> answerVOs = answerService.batchSubmitAnswers(batchDTO);
        
        // 验证结果
        assertNotNull(answerVOs);
        assertEquals(2, answerVOs.size());
    }
    
    @Test
    void testSubmitExam() {
        // 准备测试数据
        UserVO student = createTestStudent();
        ExamVO exam = createTestExamWithQuestions();
        ExamRecordVO examRecord = answerService.participateExam(exam.getId(), student.getId());
        
        // 提交考试
        ExamRecordVO submittedRecord = answerService.submitExam(examRecord.getId());
        
        // 验证结果
        assertNotNull(submittedRecord);
        assertEquals("SUBMITTED", submittedRecord.getStatus());
        assertNotNull(submittedRecord.getSubmitTime());
    }
    
    @Test
    void testGetAnswersByExamRecordId() {
        // 准备测试数据
        UserVO student = createTestStudent();
        ExamVO exam = createTestExamWithQuestions();
        ExamRecordVO examRecord = answerService.participateExam(exam.getId(), student.getId());
        
        // 获取题目并提交答案
        List<QuestionVO> questions = questionService.getQuestionsByExamId(exam.getId());
        assertTrue(questions.size() > 0);
        
        AnswerSubmitDTO answerSubmitDTO = new AnswerSubmitDTO();
        answerSubmitDTO.setExamRecordId(examRecord.getId());
        answerSubmitDTO.setQuestionId(questions.get(0).getId());
        answerSubmitDTO.setAnswerContent("A");
        answerService.submitAnswer(answerSubmitDTO);
        
        // 查询答案列表
        List<AnswerVO> answers = answerService.getAnswersByExamRecordId(examRecord.getId());
        
        // 验证结果
        assertNotNull(answers);
        assertTrue(answers.size() >= 1);
    }
    
    @Test
    void testGetAnswerById() {
        // 准备测试数据
        UserVO student = createTestStudent();
        ExamVO exam = createTestExamWithQuestions();
        ExamRecordVO examRecord = answerService.participateExam(exam.getId(), student.getId());
        
        // 获取题目并提交答案
        List<QuestionVO> questions = questionService.getQuestionsByExamId(exam.getId());
        assertTrue(questions.size() > 0);
        
        AnswerSubmitDTO answerSubmitDTO = new AnswerSubmitDTO();
        answerSubmitDTO.setExamRecordId(examRecord.getId());
        answerSubmitDTO.setQuestionId(questions.get(0).getId());
        answerSubmitDTO.setAnswerContent("A");
        AnswerVO createdAnswer = answerService.submitAnswer(answerSubmitDTO);
        
        // 根据ID查询答案
        AnswerVO answerVO = answerService.getAnswerById(createdAnswer.getId());
        
        // 验证结果
        assertNotNull(answerVO);
        assertEquals(createdAnswer.getId(), answerVO.getId());
        assertEquals("A", answerVO.getAnswerContent());
    }
    
    @Test
    void testGetExamRecordById() {
        // 准备测试数据
        UserVO student = createTestStudent();
        ExamVO exam = createTestExamWithQuestions();
        ExamRecordVO examRecord = answerService.participateExam(exam.getId(), student.getId());
        
        // 查询考试记录
        ExamRecordVO recordVO = answerService.getExamRecordById(examRecord.getId());
        
        // 验证结果
        assertNotNull(recordVO);
        assertEquals(examRecord.getId(), recordVO.getId());
        assertEquals(exam.getId(), recordVO.getExamId());
    }
    
    @Test
    void testParticipateExamTwice() {
        // 测试重复参加考试（应该返回已有记录）
        UserVO student = createTestStudent();
        ExamVO exam = createTestExamWithQuestions();
        
        ExamRecordVO record1 = answerService.participateExam(exam.getId(), student.getId());
        ExamRecordVO record2 = answerService.participateExam(exam.getId(), student.getId());
        
        // 应该返回同一个记录
        assertEquals(record1.getId(), record2.getId());
    }
    
    @Test
    void testSubmitAnswerNotFound() {
        // 测试提交答案时考试记录不存在
        AnswerSubmitDTO answerSubmitDTO = new AnswerSubmitDTO();
        answerSubmitDTO.setExamRecordId(99999L);
        answerSubmitDTO.setQuestionId(1L);
        answerSubmitDTO.setAnswerContent("A");
        
        assertThrows(BusinessException.class, () -> {
            answerService.submitAnswer(answerSubmitDTO);
        });
    }
}


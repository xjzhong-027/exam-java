package com.exam.service;

import com.exam.common.BusinessException;
import com.exam.dto.ExamCreateDTO;
import com.exam.dto.QuestionCreateDTO;
import com.exam.dto.QuestionUpdateDTO;
import com.exam.dto.UserRegisterDTO;
import com.exam.vo.ExamVO;
import com.exam.vo.QuestionVO;
import com.exam.vo.UserVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 题目服务测试类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@SpringBootTest
@Transactional
@Rollback
class QuestionServiceTest {
    
    @Autowired
    private QuestionService questionService;
    
    @Autowired
    private ExamService examService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 创建测试用的教师和考试
     */
    private ExamVO createTestExam() {
        UserRegisterDTO teacherDTO = new UserRegisterDTO();
        teacherDTO.setUsername("teacher_question");
        teacherDTO.setPassword("password123");
        teacherDTO.setRealName("测试教师");
        teacherDTO.setEmail("teacher_question@test.com");
        teacherDTO.setRole("TEACHER");
        UserVO teacher = userService.register(teacherDTO);
        
        ExamCreateDTO examCreateDTO = new ExamCreateDTO();
        examCreateDTO.setTitle("题目测试考试");
        examCreateDTO.setCreatorId(teacher.getId());
        examCreateDTO.setStartTime(LocalDateTime.now().plusDays(1));
        examCreateDTO.setEndTime(LocalDateTime.now().plusDays(2));
        examCreateDTO.setDuration(60);
        return examService.createExam(examCreateDTO);
    }
    
    @Test
    void testCreateQuestion() {
        // 准备测试数据
        ExamVO exam = createTestExam();
        QuestionCreateDTO questionCreateDTO = new QuestionCreateDTO();
        questionCreateDTO.setExamId(exam.getId());
        questionCreateDTO.setType("SINGLE_CHOICE");
        questionCreateDTO.setContent("Java中哪个关键字用于继承？");
        questionCreateDTO.setOptions("[\"A. extends\", \"B. implements\", \"C. super\", \"D. this\"]");
        questionCreateDTO.setCorrectAnswer("A");
        questionCreateDTO.setScore(10);
        
        // 执行创建
        QuestionVO questionVO = questionService.createQuestion(questionCreateDTO);
        
        // 验证结果
        assertNotNull(questionVO);
        assertNotNull(questionVO.getId());
        assertEquals("SINGLE_CHOICE", questionVO.getType());
        assertEquals("Java中哪个关键字用于继承？", questionVO.getContent());
        assertEquals(10, questionVO.getScore());
        assertEquals(exam.getId(), questionVO.getExamId());
    }
    
    @Test
    void testCreateQuestionMultipleChoice() {
        // 测试多选题
        ExamVO exam = createTestExam();
        QuestionCreateDTO questionCreateDTO = new QuestionCreateDTO();
        questionCreateDTO.setExamId(exam.getId());
        questionCreateDTO.setType("MULTIPLE_CHOICE");
        questionCreateDTO.setContent("以下哪些是Java的基本数据类型？");
        questionCreateDTO.setOptions("[\"A. int\", \"B. String\", \"C. boolean\", \"D. Integer\"]");
        questionCreateDTO.setCorrectAnswer("A,C");
        questionCreateDTO.setScore(15);
        
        QuestionVO questionVO = questionService.createQuestion(questionCreateDTO);
        
        assertNotNull(questionVO);
        assertEquals("MULTIPLE_CHOICE", questionVO.getType());
        assertEquals(15, questionVO.getScore());
    }
    
    @Test
    void testCreateQuestionTrueFalse() {
        // 测试判断题
        ExamVO exam = createTestExam();
        QuestionCreateDTO questionCreateDTO = new QuestionCreateDTO();
        questionCreateDTO.setExamId(exam.getId());
        questionCreateDTO.setType("TRUE_FALSE");
        questionCreateDTO.setContent("Java是一种编译型语言");
        questionCreateDTO.setCorrectAnswer("true");
        questionCreateDTO.setScore(5);
        
        QuestionVO questionVO = questionService.createQuestion(questionCreateDTO);
        
        assertNotNull(questionVO);
        assertEquals("TRUE_FALSE", questionVO.getType());
    }
    
    @Test
    void testCreateQuestionShortAnswer() {
        // 测试简答题
        ExamVO exam = createTestExam();
        QuestionCreateDTO questionCreateDTO = new QuestionCreateDTO();
        questionCreateDTO.setExamId(exam.getId());
        questionCreateDTO.setType("SHORT_ANSWER");
        questionCreateDTO.setContent("请简述Java的特点");
        questionCreateDTO.setCorrectAnswer("面向对象、平台无关、安全性高等");
        questionCreateDTO.setScore(20);
        
        QuestionVO questionVO = questionService.createQuestion(questionCreateDTO);
        
        assertNotNull(questionVO);
        assertEquals("SHORT_ANSWER", questionVO.getType());
    }
    
    @Test
    void testGetQuestionById() {
        // 先创建题目
        ExamVO exam = createTestExam();
        QuestionCreateDTO questionCreateDTO = new QuestionCreateDTO();
        questionCreateDTO.setExamId(exam.getId());
        questionCreateDTO.setType("SINGLE_CHOICE");
        questionCreateDTO.setContent("测试题目");
        questionCreateDTO.setCorrectAnswer("A");
        questionCreateDTO.setScore(10);
        QuestionVO createdQuestion = questionService.createQuestion(questionCreateDTO);
        
        // 根据ID查询
        QuestionVO questionVO = questionService.getQuestionById(createdQuestion.getId());
        
        // 验证结果
        assertNotNull(questionVO);
        assertEquals(createdQuestion.getId(), questionVO.getId());
        assertEquals("测试题目", questionVO.getContent());
    }
    
    @Test
    void testGetQuestionsByExamId() {
        // 创建多个题目
        ExamVO exam = createTestExam();
        
        QuestionCreateDTO q1 = new QuestionCreateDTO();
        q1.setExamId(exam.getId());
        q1.setType("SINGLE_CHOICE");
        q1.setContent("题目1");
        q1.setCorrectAnswer("A");
        q1.setScore(10);
        questionService.createQuestion(q1);
        
        QuestionCreateDTO q2 = new QuestionCreateDTO();
        q2.setExamId(exam.getId());
        q2.setType("SINGLE_CHOICE");
        q2.setContent("题目2");
        q2.setCorrectAnswer("B");
        q2.setScore(10);
        questionService.createQuestion(q2);
        
        // 查询该考试的所有题目
        List<QuestionVO> questions = questionService.getQuestionsByExamId(exam.getId());
        
        // 验证结果
        assertNotNull(questions);
        assertTrue(questions.size() >= 2);
    }
    
    @Test
    void testGetQuestionsByExamIdAndType() {
        // 创建不同类型的题目
        ExamVO exam = createTestExam();
        
        QuestionCreateDTO q1 = new QuestionCreateDTO();
        q1.setExamId(exam.getId());
        q1.setType("SINGLE_CHOICE");
        q1.setContent("单选题");
        q1.setCorrectAnswer("A");
        q1.setScore(10);
        questionService.createQuestion(q1);
        
        QuestionCreateDTO q2 = new QuestionCreateDTO();
        q2.setExamId(exam.getId());
        q2.setType("TRUE_FALSE");
        q2.setContent("判断题");
        q2.setCorrectAnswer("true");
        q2.setScore(5);
        questionService.createQuestion(q2);
        
        // 查询单选题
        List<QuestionVO> questions = questionService.getQuestionsByExamIdAndType(exam.getId(), "SINGLE_CHOICE");
        
        // 验证结果
        assertNotNull(questions);
        assertTrue(questions.size() >= 1);
        assertEquals("SINGLE_CHOICE", questions.get(0).getType());
    }
    
    @Test
    void testUpdateQuestion() {
        // 创建题目
        ExamVO exam = createTestExam();
        QuestionCreateDTO questionCreateDTO = new QuestionCreateDTO();
        questionCreateDTO.setExamId(exam.getId());
        questionCreateDTO.setType("SINGLE_CHOICE");
        questionCreateDTO.setContent("原始内容");
        questionCreateDTO.setCorrectAnswer("A");
        questionCreateDTO.setScore(10);
        QuestionVO createdQuestion = questionService.createQuestion(questionCreateDTO);
        
        // 更新题目
        QuestionUpdateDTO updateDTO = new QuestionUpdateDTO();
        updateDTO.setContent("更新后的内容");
        updateDTO.setScore(15);
        
        QuestionVO updatedQuestion = questionService.updateQuestion(createdQuestion.getId(), updateDTO);
        
        // 验证结果
        assertNotNull(updatedQuestion);
        assertEquals("更新后的内容", updatedQuestion.getContent());
        assertEquals(15, updatedQuestion.getScore());
    }
    
    @Test
    void testDeleteQuestion() {
        // 创建题目
        ExamVO exam = createTestExam();
        QuestionCreateDTO questionCreateDTO = new QuestionCreateDTO();
        questionCreateDTO.setExamId(exam.getId());
        questionCreateDTO.setType("SINGLE_CHOICE");
        questionCreateDTO.setContent("待删除题目");
        questionCreateDTO.setCorrectAnswer("A");
        questionCreateDTO.setScore(10);
        QuestionVO createdQuestion = questionService.createQuestion(questionCreateDTO);
        
        // 删除题目
        questionService.deleteQuestion(createdQuestion.getId());
        
        // 验证删除后查询应该抛出异常
        assertThrows(BusinessException.class, () -> {
            questionService.getQuestionById(createdQuestion.getId());
        });
    }
    
    @Test
    void testGetQuestionByIdNotFound() {
        // 查询不存在的题目
        assertThrows(BusinessException.class, () -> {
            questionService.getQuestionById(99999L);
        });
    }
}


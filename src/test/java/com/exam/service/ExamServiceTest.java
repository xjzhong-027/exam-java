package com.exam.service;

import com.exam.common.BusinessException;
import com.exam.dto.ExamCreateDTO;
import com.exam.dto.ExamUpdateDTO;
import com.exam.dto.UserRegisterDTO;
import com.exam.vo.ExamVO;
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
 * 考试服务测试类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@SpringBootTest
@Transactional
@Rollback
class ExamServiceTest {
    
    @Autowired
    private ExamService examService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 创建测试用的教师用户
     */
    private UserVO createTestTeacher() {
        UserRegisterDTO teacherDTO = new UserRegisterDTO();
        teacherDTO.setUsername("teacher_test");
        teacherDTO.setPassword("password123");
        teacherDTO.setRealName("测试教师");
        teacherDTO.setEmail("teacher@test.com");
        teacherDTO.setRole("TEACHER");
        return userService.register(teacherDTO);
    }
    
    @Test
    void testCreateExam() {
        // 准备测试数据
        UserVO teacher = createTestTeacher();
        ExamCreateDTO examCreateDTO = new ExamCreateDTO();
        examCreateDTO.setTitle("Java基础测试");
        examCreateDTO.setDescription("测试Java基础知识");
        examCreateDTO.setCreatorId(teacher.getId());
        examCreateDTO.setStartTime(LocalDateTime.now().plusDays(1));
        examCreateDTO.setEndTime(LocalDateTime.now().plusDays(2));
        examCreateDTO.setDuration(120);
        
        // 执行创建
        ExamVO examVO = examService.createExam(examCreateDTO);
        
        // 验证结果
        assertNotNull(examVO);
        assertNotNull(examVO.getId());
        assertEquals("Java基础测试", examVO.getTitle());
        assertEquals(teacher.getId(), examVO.getCreatorId());
        assertEquals(120, examVO.getDuration());
        assertEquals("NOT_STARTED", examVO.getStatus());
    }
    
    @Test
    void testGetExamById() {
        // 先创建一个考试
        UserVO teacher = createTestTeacher();
        ExamCreateDTO examCreateDTO = new ExamCreateDTO();
        examCreateDTO.setTitle("测试考试");
        examCreateDTO.setCreatorId(teacher.getId());
        examCreateDTO.setStartTime(LocalDateTime.now().plusDays(1));
        examCreateDTO.setEndTime(LocalDateTime.now().plusDays(2));
        examCreateDTO.setDuration(90);
        
        ExamVO createdExam = examService.createExam(examCreateDTO);
        
        // 根据ID查询
        ExamVO examVO = examService.getExamById(createdExam.getId());
        
        // 验证结果
        assertNotNull(examVO);
        assertEquals(createdExam.getId(), examVO.getId());
        assertEquals("测试考试", examVO.getTitle());
    }
    
    @Test
    void testGetAllExams() {
        // 创建多个考试
        UserVO teacher = createTestTeacher();
        
        ExamCreateDTO exam1 = new ExamCreateDTO();
        exam1.setTitle("考试1");
        exam1.setCreatorId(teacher.getId());
        exam1.setStartTime(LocalDateTime.now().plusDays(1));
        exam1.setEndTime(LocalDateTime.now().plusDays(2));
        exam1.setDuration(60);
        examService.createExam(exam1);
        
        ExamCreateDTO exam2 = new ExamCreateDTO();
        exam2.setTitle("考试2");
        exam2.setCreatorId(teacher.getId());
        exam2.setStartTime(LocalDateTime.now().plusDays(2));
        exam2.setEndTime(LocalDateTime.now().plusDays(3));
        exam2.setDuration(90);
        examService.createExam(exam2);
        
        // 查询所有考试
        List<ExamVO> exams = examService.getAllExams();
        
        // 验证结果
        assertNotNull(exams);
        assertTrue(exams.size() >= 2);
    }
    
    @Test
    void testGetExamsByCreatorId() {
        // 创建教师和考试
        UserVO teacher = createTestTeacher();
        
        ExamCreateDTO examCreateDTO = new ExamCreateDTO();
        examCreateDTO.setTitle("教师专属考试");
        examCreateDTO.setCreatorId(teacher.getId());
        examCreateDTO.setStartTime(LocalDateTime.now().plusDays(1));
        examCreateDTO.setEndTime(LocalDateTime.now().plusDays(2));
        examCreateDTO.setDuration(60);
        examService.createExam(examCreateDTO);
        
        // 查询该教师的考试
        List<ExamVO> exams = examService.getExamsByCreatorId(teacher.getId());
        
        // 验证结果
        assertNotNull(exams);
        assertTrue(exams.size() >= 1);
        assertEquals(teacher.getId(), exams.get(0).getCreatorId());
    }
    
    @Test
    void testGetExamsByStatus() {
        // 创建考试
        UserVO teacher = createTestTeacher();
        ExamCreateDTO examCreateDTO = new ExamCreateDTO();
        examCreateDTO.setTitle("状态测试考试");
        examCreateDTO.setCreatorId(teacher.getId());
        examCreateDTO.setStartTime(LocalDateTime.now().plusDays(1));
        examCreateDTO.setEndTime(LocalDateTime.now().plusDays(2));
        examCreateDTO.setDuration(60);
        examService.createExam(examCreateDTO);
        
        // 查询未开始的考试
        List<ExamVO> exams = examService.getExamsByStatus("NOT_STARTED");
        
        // 验证结果
        assertNotNull(exams);
        assertTrue(exams.size() >= 1);
    }
    
    @Test
    void testUpdateExam() {
        // 创建考试
        UserVO teacher = createTestTeacher();
        ExamCreateDTO examCreateDTO = new ExamCreateDTO();
        examCreateDTO.setTitle("原始标题");
        examCreateDTO.setCreatorId(teacher.getId());
        examCreateDTO.setStartTime(LocalDateTime.now().plusDays(1));
        examCreateDTO.setEndTime(LocalDateTime.now().plusDays(2));
        examCreateDTO.setDuration(60);
        ExamVO createdExam = examService.createExam(examCreateDTO);
        
        // 更新考试
        ExamUpdateDTO updateDTO = new ExamUpdateDTO();
        updateDTO.setTitle("更新后的标题");
        updateDTO.setDescription("更新后的描述");
        
        ExamVO updatedExam = examService.updateExam(createdExam.getId(), updateDTO);
        
        // 验证结果
        assertNotNull(updatedExam);
        assertEquals("更新后的标题", updatedExam.getTitle());
        assertEquals("更新后的描述", updatedExam.getDescription());
    }
    
    @Test
    void testUpdateExamStatus() {
        // 创建考试
        UserVO teacher = createTestTeacher();
        ExamCreateDTO examCreateDTO = new ExamCreateDTO();
        examCreateDTO.setTitle("状态更新测试");
        examCreateDTO.setCreatorId(teacher.getId());
        examCreateDTO.setStartTime(LocalDateTime.now().plusDays(1));
        examCreateDTO.setEndTime(LocalDateTime.now().plusDays(2));
        examCreateDTO.setDuration(60);
        ExamVO createdExam = examService.createExam(examCreateDTO);
        
        // 更新状态
        ExamVO updatedExam = examService.updateExamStatus(createdExam.getId(), "IN_PROGRESS");
        
        // 验证结果
        assertNotNull(updatedExam);
        assertEquals("IN_PROGRESS", updatedExam.getStatus());
    }
    
    @Test
    void testDeleteExam() {
        // 创建考试
        UserVO teacher = createTestTeacher();
        ExamCreateDTO examCreateDTO = new ExamCreateDTO();
        examCreateDTO.setTitle("待删除考试");
        examCreateDTO.setCreatorId(teacher.getId());
        examCreateDTO.setStartTime(LocalDateTime.now().plusDays(1));
        examCreateDTO.setEndTime(LocalDateTime.now().plusDays(2));
        examCreateDTO.setDuration(60);
        ExamVO createdExam = examService.createExam(examCreateDTO);
        
        // 删除考试
        examService.deleteExam(createdExam.getId());
        
        // 验证删除后查询应该抛出异常
        assertThrows(BusinessException.class, () -> {
            examService.getExamById(createdExam.getId());
        });
    }
    
    @Test
    void testGetExamByIdNotFound() {
        // 查询不存在的考试
        assertThrows(BusinessException.class, () -> {
            examService.getExamById(99999L);
        });
    }
}


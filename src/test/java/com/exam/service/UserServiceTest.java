package com.exam.service;

import com.exam.dto.UserRegisterDTO;
import com.exam.vo.UserVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户服务测试类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@SpringBootTest
@Transactional
@Rollback
class UserServiceTest {
    
    @Autowired
    private UserService userService;
    
    @Test
    void testRegister() {
        // 准备测试数据
        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
        userRegisterDTO.setUsername("testuser");
        userRegisterDTO.setPassword("password123");
        userRegisterDTO.setRealName("测试用户");
        userRegisterDTO.setEmail("test@example.com");
        userRegisterDTO.setRole("STUDENT");
        
        // 执行注册
        UserVO userVO = userService.register(userRegisterDTO);
        
        // 验证结果
        assertNotNull(userVO);
        assertNotNull(userVO.getId());
        assertEquals("testuser", userVO.getUsername());
        assertEquals("测试用户", userVO.getRealName());
        assertEquals("STUDENT", userVO.getRole());
    }
    
    @Test
    void testGetUserById() {
        // 先注册一个用户
        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
        userRegisterDTO.setUsername("testuser2");
        userRegisterDTO.setPassword("password123");
        userRegisterDTO.setRealName("测试用户2");
        userRegisterDTO.setEmail("test2@example.com");
        userRegisterDTO.setRole("TEACHER");
        
        UserVO registeredUser = userService.register(userRegisterDTO);
        
        // 根据ID查询
        UserVO userVO = userService.getUserById(registeredUser.getId());
        
        // 验证结果
        assertNotNull(userVO);
        assertEquals(registeredUser.getId(), userVO.getId());
        assertEquals("testuser2", userVO.getUsername());
    }
}


package com.exam.service;

import com.exam.dto.UserRegisterDTO;
import com.exam.dto.UserUpdateDTO;
import com.exam.vo.UserVO;

import java.util.List;

/**
 * 用户服务接口
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
public interface UserService {
    
    /**
     * 用户注册
     */
    UserVO register(UserRegisterDTO userRegisterDTO);
    
    /**
     * 根据ID获取用户信息
     */
    UserVO getUserById(Long id);
    
    /**
     * 根据用户名获取用户信息
     */
    UserVO getUserByUsername(String username);
    
    /**
     * 更新用户信息
     */
    UserVO updateUser(Long id, UserUpdateDTO userUpdateDTO);
    
    /**
     * 获取所有用户列表
     */
    List<UserVO> getAllUsers();
    
    /**
     * 删除用户
     */
    void deleteUser(Long id);
}


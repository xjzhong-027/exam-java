package com.exam.service.impl;

import com.exam.common.BusinessException;
import com.exam.common.ResultCode;
import com.exam.dto.UserRegisterDTO;
import com.exam.dto.UserUpdateDTO;
import com.exam.entity.User;
import com.exam.repository.UserRepository;
import com.exam.service.UserService;
import com.exam.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    
    @Override
    @Transactional
    public UserVO register(UserRegisterDTO userRegisterDTO) {
        log.info("用户注册：{}", userRegisterDTO.getUsername());
        
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(userRegisterDTO.getUsername())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (userRegisterDTO.getEmail() != null && !userRegisterDTO.getEmail().isEmpty()) {
            if (userRepository.existsByEmail(userRegisterDTO.getEmail())) {
                throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "邮箱已被注册");
            }
        }
        
        // 验证角色并转换为大写（支持大小写不敏感）
        String role = userRegisterDTO.getRole();
        if (role == null || role.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "角色参数不能为空");
        }
        
        // 转换为大写进行验证
        String roleUpper = role.toUpperCase();
        if (!"STUDENT".equals(roleUpper) && !"TEACHER".equals(roleUpper) && !"ADMIN".equals(roleUpper)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "角色参数错误，必须是STUDENT、TEACHER或ADMIN");
        }
        
        // 创建用户（使用大写的角色值）
        User user = User.builder()
                .username(userRegisterDTO.getUsername())
                .password(userRegisterDTO.getPassword()) // 实际项目中应该加密
                .realName(userRegisterDTO.getRealName())
                .email(userRegisterDTO.getEmail())
                .role(roleUpper) // 使用转换后的大写值
                .build();
        
        User savedUser = userRepository.save(user);
        log.info("用户注册成功，ID：{}", savedUser.getId());
        
        return convertToVO(savedUser);
    }
    
    @Override
    public UserVO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
        return convertToVO(user);
    }
    
    @Override
    public UserVO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
        return convertToVO(user);
    }
    
    @Override
    @Transactional
    public UserVO updateUser(Long id, UserUpdateDTO userUpdateDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
        
        // 更新邮箱时检查是否已被其他用户使用
        if (userUpdateDTO.getEmail() != null && !userUpdateDTO.getEmail().isEmpty()) {
            if (!userUpdateDTO.getEmail().equals(user.getEmail())) {
                if (userRepository.existsByEmail(userUpdateDTO.getEmail())) {
                    throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "邮箱已被注册");
                }
            }
        }
        
        // 更新字段
        if (userUpdateDTO.getRealName() != null) {
            user.setRealName(userUpdateDTO.getRealName());
        }
        if (userUpdateDTO.getEmail() != null) {
            user.setEmail(userUpdateDTO.getEmail());
        }
        
        User updatedUser = userRepository.save(user);
        log.info("用户信息更新成功，ID：{}", id);
        
        return convertToVO(updatedUser);
    }
    
    @Override
    public List<UserVO> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        userRepository.deleteById(id);
        log.info("用户删除成功，ID：{}", id);
    }
    
    /**
     * 转换为VO对象
     */
    private UserVO convertToVO(User user) {
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}


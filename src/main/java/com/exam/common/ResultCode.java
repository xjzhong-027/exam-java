package com.exam.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应码枚举
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Getter
@AllArgsConstructor
public enum ResultCode {
    
    /**
     * 成功
     */
    SUCCESS(200, "success"),
    
    /**
     * 失败
     */
    ERROR(500, "系统错误"),
    
    /**
     * 参数错误
     */
    PARAM_ERROR(400, "参数错误"),
    
    /**
     * 未授权
     */
    UNAUTHORIZED(401, "未授权"),
    
    /**
     * 禁止访问
     */
    FORBIDDEN(403, "禁止访问"),
    
    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),
    
    /**
     * 用户不存在
     */
    USER_NOT_FOUND(40401, "用户不存在"),
    
    /**
     * 考试不存在
     */
    EXAM_NOT_FOUND(40402, "考试不存在"),
    
    /**
     * 题目不存在
     */
    QUESTION_NOT_FOUND(40403, "题目不存在");
    
    /**
     * 状态码
     */
    private final Integer code;
    
    /**
     * 提示信息
     */
    private final String message;
}


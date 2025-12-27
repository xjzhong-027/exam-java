package com.exam.service.impl;

import com.exam.common.BusinessException;
import com.exam.common.ResultCode;
import com.exam.dto.ExamCreateDTO;
import com.exam.dto.ExamUpdateDTO;
import com.exam.entity.Exam;
import com.exam.repository.ExamRepository;
import com.exam.repository.UserRepository;
import com.exam.service.ExamService;
import com.exam.vo.ExamVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 考试服务实现类
 * 
 * @author Exam Team
 * @date 2025-12-07
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExamServiceImpl implements ExamService {
    
    private final ExamRepository examRepository;
    private final UserRepository userRepository;
    
    @Override
    @Transactional
    public ExamVO createExam(ExamCreateDTO examCreateDTO) {
        log.info("创建考试：{}，创建者ID：{}", examCreateDTO.getTitle(), examCreateDTO.getCreatorId());
        
        // 验证创建者是否存在
        if (!userRepository.existsById(examCreateDTO.getCreatorId())) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND.getCode(), "创建者不存在");
        }
        
        // 验证时间
        if (examCreateDTO.getEndTime().isBefore(examCreateDTO.getStartTime())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "结束时间不能早于开始时间");
        }
        
        // 确定初始状态
        String status = "NOT_STARTED";
        if (LocalDateTime.now().isAfter(examCreateDTO.getStartTime()) 
                && LocalDateTime.now().isBefore(examCreateDTO.getEndTime())) {
            status = "IN_PROGRESS";
        } else if (LocalDateTime.now().isAfter(examCreateDTO.getEndTime())) {
            status = "ENDED";
        }
        
        Exam exam = Exam.builder()
                .title(examCreateDTO.getTitle())
                .description(examCreateDTO.getDescription())
                .creatorId(examCreateDTO.getCreatorId())
                .startTime(examCreateDTO.getStartTime())
                .endTime(examCreateDTO.getEndTime())
                .duration(examCreateDTO.getDuration())
                .status(status)
                .build();
        
        Exam savedExam = examRepository.save(exam);
        log.info("考试创建成功，ID：{}", savedExam.getId());
        
        return convertToVO(savedExam);
    }
    
    @Override
    public ExamVO getExamById(Long id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.EXAM_NOT_FOUND));
        return convertToVO(exam);
    }
    
    @Override
    public List<ExamVO> getAllExams() {
        List<Exam> exams = examRepository.findAll();
        return exams.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ExamVO> getExamsByCreatorId(Long creatorId) {
        List<Exam> exams = examRepository.findByCreatorId(creatorId);
        return exams.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ExamVO> getExamsByStatus(String status) {
        List<Exam> exams = examRepository.findByStatus(status);
        return exams.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public ExamVO updateExam(Long id, ExamUpdateDTO examUpdateDTO) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.EXAM_NOT_FOUND));
        
        if (examUpdateDTO.getTitle() != null) {
            exam.setTitle(examUpdateDTO.getTitle());
        }
        if (examUpdateDTO.getDescription() != null) {
            exam.setDescription(examUpdateDTO.getDescription());
        }
        if (examUpdateDTO.getStartTime() != null) {
            exam.setStartTime(examUpdateDTO.getStartTime());
        }
        if (examUpdateDTO.getEndTime() != null) {
            exam.setEndTime(examUpdateDTO.getEndTime());
        }
        if (examUpdateDTO.getDuration() != null) {
            exam.setDuration(examUpdateDTO.getDuration());
        }
        if (examUpdateDTO.getStatus() != null) {
            exam.setStatus(examUpdateDTO.getStatus());
        }
        
        Exam updatedExam = examRepository.save(exam);
        log.info("考试信息更新成功，ID：{}", id);
        
        return convertToVO(updatedExam);
    }
    
    @Override
    @Transactional
    public ExamVO updateExamStatus(Long id, String status) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.EXAM_NOT_FOUND));
        
        if (!"NOT_STARTED".equals(status) && !"IN_PROGRESS".equals(status) && !"ENDED".equals(status)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "状态参数错误");
        }
        
        exam.setStatus(status);
        Exam updatedExam = examRepository.save(exam);
        log.info("考试状态更新成功，ID：{}，状态：{}", id, status);
        
        return convertToVO(updatedExam);
    }
    
    @Override
    @Transactional
    public void deleteExam(Long id) {
        if (!examRepository.existsById(id)) {
            throw new BusinessException(ResultCode.EXAM_NOT_FOUND);
        }
        examRepository.deleteById(id);
        log.info("考试删除成功，ID：{}", id);
    }
    
    /**
     * 转换为VO对象
     */
    private ExamVO convertToVO(Exam exam) {
        return ExamVO.builder()
                .id(exam.getId())
                .title(exam.getTitle())
                .description(exam.getDescription())
                .creatorId(exam.getCreatorId())
                .startTime(exam.getStartTime())
                .endTime(exam.getEndTime())
                .duration(exam.getDuration())
                .status(exam.getStatus())
                .createdAt(exam.getCreatedAt())
                .updatedAt(exam.getUpdatedAt())
                .build();
    }
}


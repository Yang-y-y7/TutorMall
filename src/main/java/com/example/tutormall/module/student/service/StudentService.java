package com.example.tutormall.module.student.service;

import com.example.tutormall.module.student.dto.StudentProfileDTO;
import com.example.tutormall.module.student.vo.StudentProfileVO;

import java.util.List;

/**
 * 学员档案服务（家长端）
 */
public interface StudentService {

    List<StudentProfileVO> listByParent(Long parentId);

    StudentProfileVO getById(Long parentId, Long studentId);

    Long create(Long parentId, StudentProfileDTO dto);

    void update(Long parentId, Long studentId, StudentProfileDTO dto);

    void delete(Long parentId, Long studentId);

    void setDefault(Long parentId, Long studentId);
}

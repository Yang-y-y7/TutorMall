package com.example.tutormall.module.dict.service;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.module.dict.dto.GradeDTO;
import com.example.tutormall.module.dict.dto.SubjectDTO;
import com.example.tutormall.module.dict.vo.DictOptionVO;
import com.example.tutormall.module.dict.vo.GradeVO;
import com.example.tutormall.module.dict.vo.SubjectVO;

import java.util.List;

/**
 * 字典服务
 */
public interface DictService {

    /* ---------- 公开接口（前端下拉框） ---------- */

    List<DictOptionVO> subjectOptions();

    List<DictOptionVO> gradeOptions();

    /* ---------- 管理端 ---------- */

    PageResult<SubjectVO> pageSubjects(String keyword, PageQuery query);

    Long createSubject(SubjectDTO dto);

    void updateSubject(Long id, SubjectDTO dto);

    void deleteSubject(Long id);

    PageResult<GradeVO> pageGrades(String keyword, Integer stage, PageQuery query);

    Long createGrade(GradeDTO dto);

    void updateGrade(Long id, GradeDTO dto);

    void deleteGrade(Long id);
}

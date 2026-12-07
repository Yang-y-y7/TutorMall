package com.example.tutormall.module.student.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.module.dict.service.DictService;
import com.example.tutormall.module.dict.vo.DictOptionVO;
import com.example.tutormall.module.student.dto.StudentProfileDTO;
import com.example.tutormall.module.student.entity.StudentProfile;
import com.example.tutormall.module.student.mapper.StudentProfileMapper;
import com.example.tutormall.module.student.service.StudentService;
import com.example.tutormall.module.student.vo.StudentProfileVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 学员档案服务实现
 * <p>业务约束：一个家长最多维护 5 个孩子；第一个孩子自动设为默认；
 * 删除默认孩子时自动把剩余第一个提升为默认，避免下单页出现「无默认学员」。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private static final int MAX_CHILDREN = 5;

    private final StudentProfileMapper studentProfileMapper;
    private final DictService dictService;

    @Override
    public List<StudentProfileVO> listByParent(Long parentId) {
        List<StudentProfile> list = studentProfileMapper.selectList(Wrappers.<StudentProfile>lambdaQuery()
                .eq(StudentProfile::getParentId, parentId)
                .eq(StudentProfile::getStatus, 1)
                .orderByDesc(StudentProfile::getIsDefault)
                .orderByAsc(StudentProfile::getId));
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public StudentProfileVO getById(Long parentId, Long studentId) {
        return toVO(getOwned(parentId, studentId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long parentId, StudentProfileDTO dto) {
        Long count = studentProfileMapper.selectCount(Wrappers.<StudentProfile>lambdaQuery()
                .eq(StudentProfile::getParentId, parentId)
                .eq(StudentProfile::getStatus, 1));
        if (count != null && count >= MAX_CHILDREN) {
            throw new BizException(ResultCode.OPERATION_FAILED, "最多只能维护 " + MAX_CHILDREN + " 个学员");
        }

        StudentProfile entity = new StudentProfile();
        entity.setParentId(parentId);
        applyFields(entity, dto);
        entity.setIsDefault(count == null || count == 0 ? 1 : 0);
        entity.setStatus(1);
        studentProfileMapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long parentId, Long studentId, StudentProfileDTO dto) {
        StudentProfile entity = getOwned(parentId, studentId);
        applyFields(entity, dto);
        studentProfileMapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long parentId, Long studentId) {
        StudentProfile entity = getOwned(parentId, studentId);
        studentProfileMapper.deleteById(entity.getId());

        if (Objects.equals(entity.getIsDefault(), 1)) {
            List<StudentProfile> rest = studentProfileMapper.selectList(Wrappers.<StudentProfile>lambdaQuery()
                    .eq(StudentProfile::getParentId, parentId)
                    .eq(StudentProfile::getStatus, 1)
                    .orderByAsc(StudentProfile::getId));
            if (!rest.isEmpty()) {
                StudentProfile first = rest.get(0);
                first.setIsDefault(1);
                studentProfileMapper.updateById(first);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long parentId, Long studentId) {
        getOwned(parentId, studentId);
        StudentProfile reset = new StudentProfile();
        reset.setIsDefault(0);
        studentProfileMapper.update(reset, Wrappers.<StudentProfile>lambdaUpdate()
                .eq(StudentProfile::getParentId, parentId)
                .eq(StudentProfile::getIsDefault, 1));

        StudentProfile target = new StudentProfile();
        target.setId(studentId);
        target.setIsDefault(1);
        studentProfileMapper.updateById(target);
    }

    // ------------------------------------------------------------------

    private StudentProfile getOwned(Long parentId, Long studentId) {
        StudentProfile entity = studentProfileMapper.selectById(studentId);
        if (entity == null) {
            throw new BizException(ResultCode.NOT_FOUND, "学员不存在");
        }
        if (!entity.getParentId().equals(parentId)) {
            throw new BizException(ResultCode.FORBIDDEN, "只能操作自己名下的学员");
        }
        return entity;
    }

    private void applyFields(StudentProfile entity, StudentProfileDTO dto) {
        entity.setStudentName(dto.getStudentName());
        entity.setGender(dto.getGender() == null ? 0 : dto.getGender());
        entity.setBirthYear(dto.getBirthYear());
        entity.setGradeId(dto.getGradeId());
        entity.setGradeName(resolveGradeName(dto.getGradeId()));
        entity.setSchool(dto.getSchool());
        entity.setWeakSubjectIds(joinIds(dto.getWeakSubjectIds()));
        entity.setLearnGoal(dto.getLearnGoal());
    }

    private String resolveGradeName(Long gradeId) {
        return dictService.gradeOptions().stream()
                .filter(option -> option.getId().equals(gradeId))
                .map(DictOptionVO::getName)
                .findFirst()
                .orElseThrow(() -> new BizException(ResultCode.PARAM_ERROR, "年级不存在"));
    }

    private String joinIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return null;
        }
        return ids.stream().distinct().map(String::valueOf).collect(Collectors.joining(","));
    }

    private List<Long> splitIds(String value) {
        if (!StringUtils.hasText(value)) {
            return Collections.emptyList();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(Long::valueOf)
                .collect(Collectors.toList());
    }

    private StudentProfileVO toVO(StudentProfile entity) {
        StudentProfileVO vo = new StudentProfileVO();
        vo.setId(entity.getId());
        vo.setStudentName(entity.getStudentName());
        vo.setGender(entity.getGender());
        vo.setGenderDesc(genderDesc(entity.getGender()));
        vo.setAge(ageOf(entity.getBirthYear()));
        vo.setGradeId(entity.getGradeId());
        vo.setGradeName(entity.getGradeName());
        vo.setSchool(entity.getSchool());
        vo.setLearnGoal(entity.getLearnGoal());
        vo.setIsDefault(Objects.equals(entity.getIsDefault(), 1));
        vo.setCreateTime(entity.getCreateTime());

        List<Long> subjectIds = splitIds(entity.getWeakSubjectIds());
        vo.setWeakSubjectIds(subjectIds);
        vo.setWeakSubjectNames(resolveSubjectNames(subjectIds));
        return vo;
    }

    private List<String> resolveSubjectNames(List<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, String> nameMap = dictService.subjectOptions().stream()
                .collect(Collectors.toMap(DictOptionVO::getId, DictOptionVO::getName, (a, b) -> a));
        return ids.stream()
                .map(nameMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private String genderDesc(Integer gender) {
        if (gender == null) {
            return "未知";
        }
        return switch (gender) {
            case 1 -> "男";
            case 2 -> "女";
            default -> "未知";
        };
    }

    private Integer ageOf(Integer birthYear) {
        if (birthYear == null) {
            return null;
        }
        return LocalDate.now().getYear() - birthYear;
    }
}

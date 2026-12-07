package com.example.tutormall.module.course.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.tutormall.common.enums.CourseTypeEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.module.course.dto.CourseDTO;
import com.example.tutormall.module.course.entity.Course;
import com.example.tutormall.module.course.mapper.CourseMapper;
import com.example.tutormall.module.teacher.service.TeacherCacheService;
import com.example.tutormall.module.course.service.CourseService;
import com.example.tutormall.module.course.vo.CourseVO;
import com.example.tutormall.module.dict.service.DictService;
import com.example.tutormall.module.dict.vo.DictOptionVO;
import com.example.tutormall.module.schedule.entity.TeacherSchedule;
import com.example.tutormall.module.schedule.mapper.TeacherScheduleMapper;
import com.example.tutormall.module.teacher.entity.TeacherProfile;
import com.example.tutormall.module.teacher.entity.TeacherSubject;
import com.example.tutormall.module.teacher.mapper.TeacherSubjectMapper;
import com.example.tutormall.module.teacher.mapper.TeacherProfileMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 课程服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final TeacherScheduleMapper scheduleMapper;
    private final TeacherSubjectMapper teacherSubjectMapper;
    private final DictService dictService;
    private final TeacherCacheService teacherCacheService;

    @Override
    public List<CourseVO> myCourses() {
        TeacherProfile profile = requireProfile();
        return fillDesc(courseMapper.selectVoByTeacherId(profile.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CourseDTO dto) {
        TeacherProfile profile = requireProfile();
        validateDict(dto);

        Course entity = new Course();
        entity.setTeacherId(profile.getId());
        applyFields(entity, dto);
        entity.setSales(0);
        courseMapper.insert(entity);
        // 课程科目必须出现在「可教科目」里，否则家长按科目筛选搜不到这位老师
        syncTeacherSubject(profile.getId(), dto);
        teacherCacheService.evict(profile.getId());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long courseId, CourseDTO dto) {
        TeacherProfile profile = requireProfile();
        Course entity = getOwned(profile.getId(), courseId);
        validateDict(dto);
        applyFields(entity, dto);
        courseMapper.updateById(entity);
        syncTeacherSubject(profile.getId(), dto);
        teacherCacheService.evict(profile.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long courseId) {
        TeacherProfile profile = requireProfile();
        Course entity = getOwned(profile.getId(), courseId);

        Long activeSchedules = scheduleMapper.selectCount(Wrappers.<TeacherSchedule>lambdaQuery()
                .eq(TeacherSchedule::getCourseId, courseId)
                .in(TeacherSchedule::getStatus, 1, 2));
        if (activeSchedules != null && activeSchedules > 0) {
            throw new BizException(ResultCode.OPERATION_FAILED,
                    "该课程还有已锁定或已预约的时段，请先处理这些时段后再删除");
        }

        courseMapper.deleteById(entity.getId());
        // 课程删除后，未约定时段一并停用，避免家长看到无法下单的时段
        scheduleMapper.update(null, Wrappers.<TeacherSchedule>lambdaUpdate()
                .eq(TeacherSchedule::getCourseId, courseId)
                .eq(TeacherSchedule::getStatus, 0)
                .set(TeacherSchedule::getStatus, 5));
        teacherCacheService.evict(profile.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long courseId, boolean online) {
        TeacherProfile profile = requireProfile();
        Course entity = getOwned(profile.getId(), courseId);
        entity.setStatus(online ? 1 : 0);
        courseMapper.updateById(entity);
        teacherCacheService.evict(profile.getId());
    }

    @Override
    public List<CourseVO> listOnlineByTeacher(Long teacherId) {
        return fillDesc(courseMapper.selectOnlineByTeacherId(teacherId));
    }

    // ------------------------------------------------------------------

    /**
     * 把课程使用的「科目 + 年级」补进可教科目：
     * <p>可教科目决定家长按科目筛选能否命中，课程与它两套数据若脱节，
     * 会出现「有数学课但按数学搜不到」的情况。已存在则不覆盖老师手设的时薪。</p>
     */
    private void syncTeacherSubject(Long teacherId, CourseDTO dto) {
        Long exists = teacherSubjectMapper.selectCount(Wrappers.<TeacherSubject>lambdaQuery()
                .eq(TeacherSubject::getTeacherId, teacherId)
                .eq(TeacherSubject::getSubjectId, dto.getSubjectId())
                .eq(TeacherSubject::getGradeId, dto.getGradeId()));
        if (exists != null && exists > 0) {
            return;
        }
        TeacherSubject entity = new TeacherSubject();
        entity.setTeacherId(teacherId);
        entity.setSubjectId(dto.getSubjectId());
        entity.setGradeId(dto.getGradeId());
        entity.setPrice(dto.getPrice());
        entity.setStatus(1);
        teacherSubjectMapper.insert(entity);

        // 冗余最低价：列表「¥X 起」与可教科目保持一致
        List<TeacherSubject> rows = teacherSubjectMapper.selectList(Wrappers.<TeacherSubject>lambdaQuery()
                .eq(TeacherSubject::getTeacherId, teacherId)
                .eq(TeacherSubject::getStatus, 1));
        BigDecimal min = rows.stream()
                .map(TeacherSubject::getPrice)
                .filter(Objects::nonNull)
                .min(BigDecimal::compareTo)
                .orElse(null);
        if (min != null) {
            teacherProfileMapper.update(null, Wrappers.<TeacherProfile>lambdaUpdate()
                    .eq(TeacherProfile::getId, teacherId)
                    .set(TeacherProfile::getHourlyPrice, min));
        }
        log.info("课程科目已同步到可教科目：teacherId={}，subjectId={}，gradeId={}",
                teacherId, dto.getSubjectId(), dto.getGradeId());
    }

    private TeacherProfile requireProfile() {
        TeacherProfile profile = teacherProfileMapper.selectOne(Wrappers.<TeacherProfile>lambdaQuery()
                .eq(TeacherProfile::getUserId, SecurityUtils.getUserId()));
        if (profile == null) {
            throw new BizException(ResultCode.TEACHER_NOT_VERIFIED);
        }
        return profile;
    }

    private Course getOwned(Long teacherId, Long courseId) {
        Course entity = courseMapper.selectById(courseId);
        if (entity == null) {
            throw new BizException(ResultCode.COURSE_NOT_FOUND);
        }
        if (!Objects.equals(entity.getTeacherId(), teacherId)) {
            throw new BizException(ResultCode.FORBIDDEN, "只能操作自己的课程");
        }
        return entity;
    }

    private void validateDict(CourseDTO dto) {
        Set<Long> subjectIds = dictService.subjectOptions().stream()
                .map(DictOptionVO::getId).collect(Collectors.toSet());
        Set<Long> gradeIds = dictService.gradeOptions().stream()
                .map(DictOptionVO::getId).collect(Collectors.toSet());
        if (!subjectIds.contains(dto.getSubjectId())) {
            throw new BizException(ResultCode.PARAM_ERROR, "科目不存在");
        }
        if (!gradeIds.contains(dto.getGradeId())) {
            throw new BizException(ResultCode.PARAM_ERROR, "年级不存在");
        }
    }

    private void applyFields(Course entity, CourseDTO dto) {
        entity.setSubjectId(dto.getSubjectId());
        entity.setGradeId(dto.getGradeId());
        entity.setCourseName(dto.getCourseName());
        entity.setCourseType(dto.getCourseType());
        entity.setDuration(dto.getDuration());
        entity.setPrice(dto.getPrice());
        entity.setLessonCount(dto.getLessonCount() == null ? 1 : dto.getLessonCount());
        entity.setValidDays(dto.getValidDays() == null ? 0 : dto.getValidDays());
        entity.setDescription(dto.getDescription());
        entity.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
    }

    private List<CourseVO> fillDesc(List<CourseVO> list) {
        list.forEach(vo -> vo.setCourseTypeDesc(CourseTypeEnum.descOf(vo.getCourseType())));
        return list;
    }
}

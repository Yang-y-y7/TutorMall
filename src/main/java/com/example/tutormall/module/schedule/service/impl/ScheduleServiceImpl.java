package com.example.tutormall.module.schedule.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.tutormall.common.enums.ScheduleStatusEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.module.course.entity.Course;
import com.example.tutormall.module.course.mapper.CourseMapper;
import com.example.tutormall.module.order.entity.BookingOrder;
import com.example.tutormall.module.order.mapper.BookingOrderMapper;
import com.example.tutormall.module.schedule.dto.ScheduleBatchDTO;
import com.example.tutormall.module.schedule.dto.ScheduleSingleDTO;
import com.example.tutormall.module.schedule.dto.TimeSlotDTO;
import com.example.tutormall.module.schedule.entity.TeacherSchedule;
import com.example.tutormall.module.schedule.mapper.TeacherScheduleMapper;
import com.example.tutormall.module.teacher.service.TeacherCacheService;
import com.example.tutormall.module.schedule.service.ScheduleService;
import com.example.tutormall.module.schedule.vo.BatchResultVO;
import com.example.tutormall.module.schedule.vo.DaySlotsVO;
import com.example.tutormall.module.schedule.vo.ScheduleVO;
import com.example.tutormall.module.teacher.entity.TeacherProfile;
import com.example.tutormall.module.teacher.mapper.TeacherProfileMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 排课服务实现
 * <p>三重防护：区间重叠校验（业务语义）+ 唯一索引（数据库兜底）+ 乐观锁 version（并发改价）。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    /** 单次批量排课最长跨度（天） */
    private static final int MAX_RANGE_DAYS = 60;
    /** 单次批量排课最多生成的时段数 */
    private static final int MAX_TOTAL_SLOTS = 500;
    private static final String[] WEEKDAY_DESC = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};

    private final TeacherScheduleMapper scheduleMapper;
    private final CourseMapper courseMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final BookingOrderMapper orderMapper;
    private final TeacherCacheService teacherCacheService;

    /* ==================== 老师端 ==================== */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchResultVO batchCreate(ScheduleBatchDTO dto) {
        TeacherProfile profile = requireProfile();
        Course course = getOwnedCourse(profile.getId(), dto.getCourseId());

        if (dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new BizException(ResultCode.PARAM_ERROR, "开始日期不能晚于结束日期");
        }
        long rangeDays = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;
        if (rangeDays > MAX_RANGE_DAYS) {
            throw new BizException(ResultCode.PARAM_ERROR, "单次排课跨度不能超过 " + MAX_RANGE_DAYS + " 天");
        }
        if (dto.getStartDate().isBefore(LocalDate.now())) {
            throw new BizException(ResultCode.PARAM_ERROR, "开始日期不能早于今天");
        }

        List<TimeSlotDTO> slots = dto.getSlots().stream()
                .filter(slot -> slot.getStartTime().isBefore(slot.getEndTime()))
                .collect(Collectors.toList());
        if (slots.isEmpty()) {
            throw new BizException(ResultCode.PARAM_ERROR, "每个时间段的结束时间必须晚于开始时间");
        }

        List<LocalDate> dates = new ArrayList<>();
        for (LocalDate date = dto.getStartDate(); !date.isAfter(dto.getEndDate()); date = date.plusDays(1)) {
            if (dto.getWeekdays().contains(date.getDayOfWeek().getValue())) {
                dates.add(date);
            }
        }
        if (dates.isEmpty()) {
            throw new BizException(ResultCode.PARAM_ERROR, "所选日期范围内没有匹配的星期");
        }
        if ((long) dates.size() * slots.size() > MAX_TOTAL_SLOTS) {
            throw new BizException(ResultCode.PARAM_ERROR,
                    "本次将生成 " + dates.size() * slots.size() + " 个时段，超过单次上限 " + MAX_TOTAL_SLOTS);
        }

        int created = 0;
        int skipped = 0;
        for (LocalDate date : dates) {
            for (TimeSlotDTO slot : slots) {
                BigDecimal price = slot.getPrice() == null ? course.getPrice() : slot.getPrice();
                if (insertSafely(profile.getId(), course.getId(), date,
                        slot.getStartTime(), slot.getEndTime(), price, null)) {
                    created++;
                } else {
                    skipped++;
                }
            }
        }
        log.info("老师 {} 批量排课：生成 {} 条，跳过 {} 条", profile.getId(), created, skipped);
        teacherCacheService.evict(profile.getId());
        return new BatchResultVO(created, skipped);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSingle(ScheduleSingleDTO dto) {
        TeacherProfile profile = requireProfile();
        Course course = getOwnedCourse(profile.getId(), dto.getCourseId());

        if (!dto.getStartTime().isBefore(dto.getEndTime())) {
            throw new BizException(ResultCode.PARAM_ERROR, "结束时间必须晚于开始时间");
        }
        if (dto.getTeachDate().isBefore(LocalDate.now())) {
            throw new BizException(ResultCode.PARAM_ERROR, "上课日期不能早于今天");
        }
        Long overlap = scheduleMapper.countOverlap(profile.getId(), dto.getTeachDate(),
                dto.getStartTime(), dto.getEndTime());
        if (overlap != null && overlap > 0) {
            throw new BizException(ResultCode.SCHEDULE_TIME_CONFLICT);
        }

        TeacherSchedule entity = new TeacherSchedule();
        entity.setTeacherId(profile.getId());
        entity.setCourseId(course.getId());
        entity.setTeachDate(dto.getTeachDate());
        entity.setStartTime(dto.getStartTime());
        entity.setEndTime(dto.getEndTime());
        entity.setPrice(dto.getPrice() == null ? course.getPrice() : dto.getPrice());
        entity.setStatus(ScheduleStatusEnum.AVAILABLE.getCode());
        entity.setRemark(dto.getRemark());
        entity.setVersion(0);
        try {
            scheduleMapper.insert(entity);
        } catch (DuplicateKeyException e) {
            throw new BizException(ResultCode.SCHEDULE_TIME_CONFLICT);
        }
        teacherCacheService.evict(profile.getId());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(Long scheduleId) {
        TeacherProfile profile = requireProfile();
        TeacherSchedule entity = getOwnedSchedule(profile.getId(), scheduleId);
        if (!Objects.equals(entity.getStatus(), ScheduleStatusEnum.AVAILABLE.getCode())
                && !Objects.equals(entity.getStatus(), ScheduleStatusEnum.DISABLED.getCode())) {
            throw new BizException(ResultCode.OPERATION_FAILED, "该时段已被锁定或已预约，不能删除");
        }
        scheduleMapper.deleteById(scheduleId);
        teacherCacheService.evict(profile.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long scheduleId, boolean enabled) {
        TeacherProfile profile = requireProfile();
        TeacherSchedule entity = getOwnedSchedule(profile.getId(), scheduleId);
        int target = enabled ? ScheduleStatusEnum.AVAILABLE.getCode() : ScheduleStatusEnum.DISABLED.getCode();
        if (Objects.equals(entity.getStatus(), ScheduleStatusEnum.LOCKED.getCode())
                || Objects.equals(entity.getStatus(), ScheduleStatusEnum.BOOKED.getCode())) {
            throw new BizException(ResultCode.OPERATION_FAILED, "该时段已被预约，不能修改状态");
        }
        scheduleMapper.update(null, Wrappers.<TeacherSchedule>lambdaUpdate()
                .eq(TeacherSchedule::getId, scheduleId)
                .set(TeacherSchedule::getStatus, target));
        teacherCacheService.evict(profile.getId());
    }

    @Override
    public List<ScheduleVO> monthCalendar(String month) {
        TeacherProfile profile = requireProfile();
        YearMonth yearMonth;
        try {
            yearMonth = YearMonth.parse(month);
        } catch (Exception e) {
            throw new BizException(ResultCode.PARAM_ERROR, "月份格式应为 yyyy-MM");
        }
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        List<TeacherSchedule> schedules = scheduleMapper.selectList(Wrappers.<TeacherSchedule>lambdaQuery()
                .eq(TeacherSchedule::getTeacherId, profile.getId())
                .between(TeacherSchedule::getTeachDate, start, end)
                .orderByAsc(TeacherSchedule::getTeachDate)
                .orderByAsc(TeacherSchedule::getStartTime));
        return toVOList(schedules);
    }

    /* ==================== 家长端 ==================== */

    @Override
    public List<DaySlotsVO> availableSlots(Long teacherId, int days) {
        int range = Math.min(Math.max(days, 1), 60);
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(range - 1L);

        List<TeacherSchedule> list = scheduleMapper.selectAvailable(teacherId, start, end);
        if (list.isEmpty()) {
            return new ArrayList<>();
        }

        // 只保留上架课程的时段
        Set<Long> onlineCourseIds = courseMapper.selectList(Wrappers.<Course>lambdaQuery()
                        .eq(Course::getTeacherId, teacherId)
                        .eq(Course::getStatus, 1))
                .stream().map(Course::getId).collect(Collectors.toSet());
        list = list.stream()
                .filter(item -> onlineCourseIds.contains(item.getCourseId()))
                .collect(Collectors.toList());
        if (list.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, String> courseNameMap = loadCourseNames(list.stream()
                .map(TeacherSchedule::getCourseId).collect(Collectors.toList()));

        Map<LocalDate, List<TeacherSchedule>> grouped = new TreeMap<>();
        for (TeacherSchedule item : list) {
            grouped.computeIfAbsent(item.getTeachDate(), key -> new ArrayList<>()).add(item);
        }

        List<DaySlotsVO> result = new ArrayList<>();
        grouped.forEach((date, items) -> {
            DaySlotsVO day = new DaySlotsVO();
            day.setDate(date);
            day.setWeekdayDesc(WEEKDAY_DESC[date.getDayOfWeek().getValue() - 1]);
            List<DaySlotsVO.Slot> slots = items.stream().map(item -> {
                DaySlotsVO.Slot slot = new DaySlotsVO.Slot();
                slot.setId(item.getId());
                slot.setCourseId(item.getCourseId());
                slot.setCourseName(courseNameMap.get(item.getCourseId()));
                slot.setStartTime(item.getStartTime());
                slot.setEndTime(item.getEndTime());
                slot.setPrice(item.getPrice());
                return slot;
            }).collect(Collectors.toList());
            day.setSlots(slots);
            result.add(day);
        });
        return result;
    }

    /* ==================== 供订单流程调用 ==================== */

    @Override
    public boolean tryLock(Long scheduleId, Long orderId, LocalDateTime lockExpire) {
        return scheduleMapper.lockSlot(scheduleId, orderId, lockExpire) > 0;
    }

    @Override
    public void confirmBooked(Long scheduleId, Long orderId) {
        if (scheduleMapper.confirmBooked(scheduleId, orderId) == 0) {
            log.warn("时段 {} 由锁定转已约失败，orderId={}", scheduleId, orderId);
        }
    }

    @Override
    public void releaseBySchedule(Long scheduleId) {
        if (scheduleId != null) {
            scheduleMapper.release(scheduleId);
        }
    }

    @Override
    public void markFinished(Long scheduleId) {
        if (scheduleId != null) {
            scheduleMapper.markFinished(scheduleId);
        }
    }

    @Override
    public int releaseExpiredLocks() {
        return scheduleMapper.releaseExpiredLocks();
    }

    /* ==================== 私有方法 ==================== */

    /**
     * 插入单个时段：重叠或唯一索引冲突都视为跳过而不是整体失败
     */
    private boolean insertSafely(Long teacherId, Long courseId, LocalDate date,
                                 LocalTime start, LocalTime end,
                                 BigDecimal price, String remark) {
        Long overlap = scheduleMapper.countOverlap(teacherId, date, start, end);
        if (overlap != null && overlap > 0) {
            return false;
        }
        TeacherSchedule entity = new TeacherSchedule();
        entity.setTeacherId(teacherId);
        entity.setCourseId(courseId);
        entity.setTeachDate(date);
        entity.setStartTime(start);
        entity.setEndTime(end);
        entity.setPrice(price);
        entity.setStatus(ScheduleStatusEnum.AVAILABLE.getCode());
        entity.setRemark(remark);
        entity.setVersion(0);
        try {
            scheduleMapper.insert(entity);
            return true;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }

    private TeacherProfile requireProfile() {
        TeacherProfile profile = teacherProfileMapper.selectOne(Wrappers.<TeacherProfile>lambdaQuery()
                .eq(TeacherProfile::getUserId, SecurityUtils.getUserId()));
        if (profile == null) {
            throw new BizException(ResultCode.TEACHER_NOT_VERIFIED);
        }
        return profile;
    }

    private Course getOwnedCourse(Long teacherId, Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BizException(ResultCode.COURSE_NOT_FOUND);
        }
        if (!Objects.equals(course.getTeacherId(), teacherId)) {
            throw new BizException(ResultCode.FORBIDDEN, "只能给自己的课程排课");
        }
        return course;
    }

    private TeacherSchedule getOwnedSchedule(Long teacherId, Long scheduleId) {
        TeacherSchedule entity = scheduleMapper.selectById(scheduleId);
        if (entity == null) {
            throw new BizException(ResultCode.SCHEDULE_NOT_FOUND);
        }
        if (!Objects.equals(entity.getTeacherId(), teacherId)) {
            throw new BizException(ResultCode.SCHEDULE_OWNER_ERROR);
        }
        return entity;
    }

    private Map<Long, String> loadCourseNames(List<Long> courseIds) {
        if (courseIds.isEmpty()) {
            return new LinkedHashMap<>();
        }
        return courseMapper.selectBatchIds(courseIds.stream().distinct().collect(Collectors.toList()))
                .stream().collect(Collectors.toMap(Course::getId, Course::getCourseName, (a, b) -> a));
    }

    private List<ScheduleVO> toVOList(List<TeacherSchedule> schedules) {
        if (schedules.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, String> courseNameMap = loadCourseNames(schedules.stream()
                .map(TeacherSchedule::getCourseId).collect(Collectors.toList()));

        List<Long> orderIds = schedules.stream().map(TeacherSchedule::getOrderId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> studentNameMap = orderIds.isEmpty() ? new LinkedHashMap<>()
                : orderMapper.selectBatchIds(orderIds).stream()
                .collect(Collectors.toMap(BookingOrder::getId, BookingOrder::getStudentName, (a, b) -> a));

        List<ScheduleVO> result = new ArrayList<>(schedules.size());
        for (TeacherSchedule item : schedules) {
            ScheduleVO vo = new ScheduleVO();
            vo.setId(item.getId());
            vo.setCourseId(item.getCourseId());
            vo.setCourseName(courseNameMap.get(item.getCourseId()));
            vo.setTeachDate(item.getTeachDate());
            vo.setStartTime(item.getStartTime());
            vo.setEndTime(item.getEndTime());
            vo.setPrice(item.getPrice());
            vo.setStatus(item.getStatus());
            vo.setStatusDesc(ScheduleStatusEnum.descOf(item.getStatus()));
            vo.setOrderId(item.getOrderId());
            vo.setStudentName(item.getOrderId() == null ? null : studentNameMap.get(item.getOrderId()));
            vo.setRemark(item.getRemark());
            result.add(vo);
        }
        result.sort(Comparator.comparing(ScheduleVO::getTeachDate).thenComparing(ScheduleVO::getStartTime));
        return result;
    }
}

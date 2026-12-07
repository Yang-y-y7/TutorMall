package com.example.tutormall.common.init;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.tutormall.common.enums.AuditStatusEnum;
import com.example.tutormall.common.enums.UserTypeEnum;
import com.example.tutormall.module.dict.entity.SysGrade;
import com.example.tutormall.module.dict.entity.SysSubject;
import com.example.tutormall.module.dict.mapper.SysGradeMapper;
import com.example.tutormall.module.dict.mapper.SysSubjectMapper;
import com.example.tutormall.module.course.entity.Course;
import com.example.tutormall.module.course.mapper.CourseMapper;
import com.example.tutormall.module.schedule.entity.TeacherSchedule;
import com.example.tutormall.module.schedule.mapper.TeacherScheduleMapper;
import com.example.tutormall.module.student.entity.StudentProfile;
import com.example.tutormall.module.student.mapper.StudentProfileMapper;
import com.example.tutormall.module.teacher.entity.TeacherCertification;
import com.example.tutormall.module.teacher.entity.TeacherProfile;
import com.example.tutormall.module.teacher.entity.TeacherSubject;
import com.example.tutormall.module.teacher.mapper.TeacherCertificationMapper;
import com.example.tutormall.module.teacher.mapper.TeacherProfileMapper;
import com.example.tutormall.module.teacher.mapper.TeacherSubjectMapper;
import com.example.tutormall.module.user.entity.SysUser;
import com.example.tutormall.module.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 演示数据初始化：幂等执行，已存在则跳过
 *
 * <pre>
 * 管理员    admin    / admin123   管理端
 * 家长      parent01 / 123456     名下两个孩子：王小明（五年级）、王小雨（初二）
 * 家教员    teacher01/ 123456     待审核（大学生，华东师范大学 数学师范 大二）
 * 家教员    teacher02/ 123456     已通过并上架（上海交通大学 物理学 大三）
 * </pre>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final long SUPER_ADMIN_ROLE_ID = 1L;
    private static final String DEMO_STUDENT_CARD = "/uploads/demo/student-card.svg";
    private static final String DEMO_XUEXIN = "/uploads/demo/xuexin.svg";

    private final SysUserMapper sysUserMapper;
    private final SysSubjectMapper sysSubjectMapper;
    private final SysGradeMapper sysGradeMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final TeacherCertificationMapper certificationMapper;
    private final TeacherSubjectMapper teacherSubjectMapper;
    private final CourseMapper courseMapper;
    private final TeacherScheduleMapper scheduleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(String... args) {
        Long adminId = createUser("admin", "admin123", "13900000000", "平台管理员",
                UserTypeEnum.ADMIN.getCode());
        bindSuperAdminRole(adminId);

        seedParent();
        seedTeacher(adminId, "teacher01", "13800000002", "王浩然", 1, "华东师范大学",
                "数学与应用数学（师范）", 2023, 2, 1, "江苏", 651,
                "高考数学 145 分，带过 2 名初三学生，擅长函数与几何",
                "120", "上海", "闵行区", false);
        seedTeacher(adminId, "teacher02", "13800000003", "李思远", 1, "上海交通大学",
                "物理学", 2022, 3, 1, "浙江", 668,
                "物理竞赛省二等奖，擅长初高中物理与数学",
                "150", "上海", "徐汇区", true);
    }

    /* ------------------------------------------------------------------ */

    private Long createUser(String username, String rawPassword, String phone,
                            String nickname, Integer userType) {
        SysUser exists = sysUserMapper.selectOne(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username));
        if (exists != null) {
            return exists.getId();
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setPhone(phone);
        user.setNickname(nickname);
        user.setUserType(userType);
        user.setGender(0);
        user.setStatus(1);
        sysUserMapper.insert(user);
        log.info("初始化演示账号 {}，初始密码 {}", username, rawPassword);
        return user.getId();
    }

    private void bindSuperAdminRole(Long userId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user_role WHERE user_id = ? AND role_id = ?",
                Integer.class, userId, SUPER_ADMIN_ROLE_ID);
        if (count == null || count == 0) {
            jdbcTemplate.update("INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)",
                    userId, SUPER_ADMIN_ROLE_ID);
            log.info("已为管理员 {} 绑定超级管理员角色", userId);
        }
    }

    /**
     * 家长账号 + 名下的两个学员
     */
    private void seedParent() {
        Long parentId = createUser("parent01", "123456", "13800000001", "王女士",
                UserTypeEnum.PARENT.getCode());

        Long exists = studentProfileMapper.selectCount(Wrappers.<StudentProfile>lambdaQuery()
                .eq(StudentProfile::getParentId, parentId));
        if (exists != null && exists > 0) {
            return;
        }

        createStudent(parentId, "王小明", 1, 2013, "g5", "实验小学", "2,3",
                "函数与几何基础薄弱，希望两个月内把成绩提到 90 分以上", 1);
        createStudent(parentId, "王小雨", 2, 2010, "g8", "实验中学", "4",
                "物理刚入门，需要梳理受力分析与电路基础", 0);
        log.info("已初始化家长演示账号下的 2 名学员");
    }

    private void createStudent(Long parentId, String name, int gender, int birthYear,
                               String gradeCode, String school, String weakSubjects,
                               String goal, int isDefault) {
        StudentProfile student = new StudentProfile();
        student.setParentId(parentId);
        student.setStudentName(name);
        student.setGender(gender);
        student.setBirthYear(birthYear);
        student.setGradeId(gradeId(gradeCode));
        student.setGradeName(gradeName(gradeCode));
        student.setSchool(school);
        student.setWeakSubjectIds(weakSubjects);
        student.setLearnGoal(goal);
        student.setIsDefault(isDefault);
        student.setStatus(1);
        studentProfileMapper.insert(student);
    }

    /**
     * 家教老师（在校大学生）演示数据：档案 + 认证材料 + 科目定价
     */
    private void seedTeacher(Long adminId, String username, String phone, String realName,
                             int gender, String school, String major, int enrollYear,
                             int gradeLevel, int educationStage, String gaokaoProvince,
                             int gaokaoScore, String advantage, String price,
                             String city, String district, boolean approved) {
        Long userId = createUser(username, "123456", phone, realName,
                UserTypeEnum.TEACHER.getCode());

        TeacherProfile exists = teacherProfileMapper.selectOne(Wrappers.<TeacherProfile>lambdaQuery()
                .eq(TeacherProfile::getUserId, userId));
        if (exists != null) {
            // 档案已存在时也要补齐课程与时段，保证历史数据在升级后仍可演示
            ensureCourseAndSchedules(exists.getId());
            return;
        }

        TeacherProfile profile = new TeacherProfile();
        profile.setUserId(userId);
        profile.setRealName(realName);
        profile.setGender(gender);
        profile.setSchool(school);
        profile.setMajor(major);
        profile.setEnrollYear(enrollYear);
        profile.setGradeLevel(gradeLevel);
        profile.setEducationStage(educationStage);
        profile.setIsNormalMajor(1);
        profile.setGaokaoProvince(gaokaoProvince);
        profile.setGaokaoScore(gaokaoScore);
        profile.setAdvantageDesc(advantage);
        profile.setTeachYears(new BigDecimal("1.5"));
        profile.setCity(city);
        profile.setDistrict(district);
        profile.setTeachMode(3);
        profile.setIntro("在校大学生，性格耐心，讲课喜欢先拆解知识点再带做题，"
                + "课后会把当堂错题整理成笔记发给家长。");
        profile.setTeachStyle("耐心细致,善于拆解难题");
        profile.setHourlyPrice(new BigDecimal(price));
        profile.setRatingAvg(new BigDecimal("5.00"));
        profile.setRatingCount(0);
        profile.setOrderCount(0);
        profile.setViewCount(0);
        profile.setAuditStatus(approved ? AuditStatusEnum.APPROVED.getCode()
                : AuditStatusEnum.PENDING.getCode());
        profile.setStatus(approved ? 1 : 0);
        profile.setSubmitTime(LocalDateTime.now());
        profile.setAuditTimes(1);
        profile.setIsRecommend(0);
        profile.setCreditScore(100);
        profile.setBalance(BigDecimal.ZERO);
        profile.setFrozenBalance(BigDecimal.ZERO);
        if (approved) {
            profile.setAuditorId(adminId);
            profile.setAuditTime(LocalDateTime.now());
        }
        teacherProfileMapper.insert(profile);

        addCertification(profile.getId(), 1, "学生证", "1020" + enrollYear + "1234", DEMO_STUDENT_CARD);
        addCertification(profile.getId(), 2, "学信网在线验证报告", null, DEMO_XUEXIN);

        if ("teacher01".equals(username)) {
            addSubject(profile.getId(), "math", "g7", "120");
            addSubject(profile.getId(), "math", "g8", "120");
            addSubject(profile.getId(), "math", "g9", "130");
        } else {
            addSubject(profile.getId(), "physics", "g10", "150");
            addSubject(profile.getId(), "physics", "g11", "160");
            addSubject(profile.getId(), "math", "g10", "150");
        }

        ensureCourseAndSchedules(profile.getId());

        log.info("已初始化家教老师演示数据：{}（{}）", realName, approved ? "已上架" : "待审核");
    }

    private void addCertification(Long teacherId, int certType, String certName,
                                  String certNo, String fileUrl) {
        TeacherCertification cert = new TeacherCertification();
        cert.setTeacherId(teacherId);
        cert.setCertType(certType);
        cert.setCertName(certName);
        cert.setCertNo(certNo);
        cert.setFileUrl(fileUrl);
        cert.setAuditStatus(AuditStatusEnum.PENDING.getCode());
        cert.setSort(certType);
        certificationMapper.insert(cert);
    }

    private void addSubject(Long teacherId, String subjectCode, String gradeCode, String price) {
        Long subjectId = subjectId(subjectCode);
        Long gradeId = gradeId(gradeCode);
        if (subjectId == null || gradeId == null) {
            return;
        }
        TeacherSubject subject = new TeacherSubject();
        subject.setTeacherId(teacherId);
        subject.setSubjectId(subjectId);
        subject.setGradeId(gradeId);
        subject.setPrice(new BigDecimal(price));
        subject.setStatus(1);
        teacherSubjectMapper.insert(subject);
    }

    private Long subjectId(String code) {
        SysSubject subject = sysSubjectMapper.selectOne(
                Wrappers.<SysSubject>lambdaQuery().eq(SysSubject::getSubjectCode, code));
        return subject == null ? null : subject.getId();
    }    private Long gradeId(String code) {
        SysGrade grade = sysGradeMapper.selectOne(
                Wrappers.<SysGrade>lambdaQuery().eq(SysGrade::getGradeCode, code));
        return grade == null ? null : grade.getId();
    }

    private String gradeName(String code) {
        SysGrade grade = sysGradeMapper.selectOne(
                Wrappers.<SysGrade>lambdaQuery().eq(SysGrade::getGradeCode, code));
        return grade == null ? null : grade.getGradeName();
    }

    /**
     * 保证每个演示老师至少有一门上架课程与未来 7 天的可约时段，
     * 这样「找老师 → 选时段 → 下单」链路开箱可用。
     */
    private void ensureCourseAndSchedules(Long teacherId) {
        List<TeacherSubject> subjects = teacherSubjectMapper.selectList(
                Wrappers.<TeacherSubject>lambdaQuery().eq(TeacherSubject::getTeacherId, teacherId));
        if (subjects.isEmpty()) {
            return;
        }

        Course course = courseMapper.selectOne(Wrappers.<Course>lambdaQuery()
                .eq(Course::getTeacherId, teacherId)
                .orderByAsc(Course::getId)
                .last("LIMIT 1"));
        if (course == null) {
            TeacherSubject first = subjects.get(0);
            SysSubject subject = sysSubjectMapper.selectById(first.getSubjectId());
            SysGrade grade = sysGradeMapper.selectById(first.getGradeId());
            course = new Course();
            course.setTeacherId(teacherId);
            course.setSubjectId(first.getSubjectId());
            course.setGradeId(first.getGradeId());
            course.setCourseName((grade == null ? "" : grade.getGradeName())
                    + (subject == null ? "" : subject.getSubjectName()) + " 1 对 1");
            course.setCourseType(2);
            course.setDuration(60);
            course.setPrice(first.getPrice());
            course.setLessonCount(1);
            course.setValidDays(0);
            course.setDescription("按次预约，每次 60 分钟，可先试听再决定是否长期跟课。");
            course.setSales(0);
            course.setStatus(1);
            courseMapper.insert(course);
        }

        Long future = scheduleMapper.selectCount(Wrappers.<TeacherSchedule>lambdaQuery()
                .eq(TeacherSchedule::getTeacherId, teacherId)
                .eq(TeacherSchedule::getStatus, 0)
                .ge(TeacherSchedule::getTeachDate, LocalDate.now()));
        if (future != null && future > 0) {
            return;
        }

        for (int i = 1; i <= 7; i++) {
            TeacherSchedule schedule = new TeacherSchedule();
            schedule.setTeacherId(teacherId);
            schedule.setCourseId(course.getId());
            schedule.setTeachDate(LocalDate.now().plusDays(i));
            schedule.setStartTime(LocalTime.of(19, 0));
            schedule.setEndTime(LocalTime.of(20, 0));
            schedule.setPrice(course.getPrice());
            schedule.setStatus(0);
            schedule.setVersion(0);
            try {
                scheduleMapper.insert(schedule);
            } catch (DuplicateKeyException e) {
                // 同一天同一开始时间已存在，跳过
            }
        }
    }
}

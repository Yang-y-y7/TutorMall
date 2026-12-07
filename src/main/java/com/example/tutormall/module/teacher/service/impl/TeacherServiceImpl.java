package com.example.tutormall.module.teacher.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tutormall.common.enums.AuditStatusEnum;
import com.example.tutormall.common.enums.CertTypeEnum;
import com.example.tutormall.common.enums.EducationStageEnum;
import com.example.tutormall.common.enums.GradeLevelEnum;
import com.example.tutormall.common.enums.TeachModeEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.common.utils.WebUtils;
import com.example.tutormall.module.dict.service.DictService;
import com.example.tutormall.module.dict.vo.DictOptionVO;
import com.example.tutormall.module.course.entity.Course;
import com.example.tutormall.module.course.mapper.CourseMapper;
import com.example.tutormall.module.teacher.dto.TeacherCertificationDTO;
import com.example.tutormall.module.teacher.dto.TeacherProfileDTO;
import com.example.tutormall.module.teacher.dto.TeacherSubjectDTO;
import com.example.tutormall.module.teacher.entity.TeacherCertification;
import com.example.tutormall.module.teacher.entity.TeacherProfile;
import com.example.tutormall.module.teacher.entity.TeacherSubject;
import com.example.tutormall.module.teacher.mapper.TeacherCertificationMapper;
import com.example.tutormall.module.teacher.mapper.TeacherProfileMapper;
import com.example.tutormall.module.teacher.mapper.TeacherSubjectMapper;
import com.example.tutormall.module.teacher.service.TeacherCacheService;
import com.example.tutormall.module.teacher.service.TeacherService;
import com.example.tutormall.module.teacher.vo.TeacherAuditItemVO;
import com.example.tutormall.module.teacher.vo.TeacherCertificationVO;
import com.example.tutormall.module.teacher.vo.TeacherProfileVO;
import com.example.tutormall.module.teacher.vo.TeacherSubjectVO;
import com.example.tutormall.module.user.entity.SysUser;
import com.example.tutormall.module.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 家教老师服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    /** 单个老师最多上传的认证材料数量 */
    private static final int MAX_CERTIFICATIONS = 8;

    private final TeacherProfileMapper teacherProfileMapper;
    private final TeacherCertificationMapper certificationMapper;
    private final TeacherSubjectMapper teacherSubjectMapper;
    private final CourseMapper courseMapper;
    private final SysUserMapper sysUserMapper;
    private final DictService dictService;
    private final TeacherCacheService teacherCacheService;

    /* ==================== 老师端 ==================== */

    @Override
    public TeacherProfileVO myProfile() {
        TeacherProfile profile = findByUserId(SecurityUtils.getUserId());
        return profile == null ? null : toVO(profile, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProfile(TeacherProfileDTO dto) {
        Long userId = SecurityUtils.getUserId();
        TeacherProfile profile = findByUserId(userId);
        boolean isNew = profile == null;

        if (isNew) {
            profile = new TeacherProfile();
            profile.setUserId(userId);
            profile.setAuditStatus(AuditStatusEnum.PENDING.getCode());
            profile.setStatus(0);
            profile.setRatingAvg(new BigDecimal("5.00"));
            profile.setRatingCount(0);
            profile.setOrderCount(0);
            profile.setViewCount(0);
            profile.setAuditTimes(0);
            profile.setIsRecommend(0);
            profile.setCreditScore(100);
            profile.setBalance(BigDecimal.ZERO);
            profile.setFrozenBalance(BigDecimal.ZERO);
        }

        profile.setRealName(dto.getRealName());
        profile.setGender(dto.getGender() == null ? 0 : dto.getGender());
        profile.setSchool(dto.getSchool());
        profile.setMajor(dto.getMajor());
        profile.setEnrollYear(dto.getEnrollYear());
        profile.setGradeLevel(dto.getGradeLevel());
        profile.setEducationStage(dto.getEducationStage());
        profile.setIsNormalMajor(Boolean.TRUE.equals(dto.getIsNormalMajor()) ? 1 : 0);
        profile.setGaokaoProvince(dto.getGaokaoProvince());
        profile.setGaokaoScore(dto.getGaokaoScore());
        profile.setAdvantageDesc(dto.getAdvantageDesc());
        profile.setTeachYears(dto.getTeachYears() == null ? BigDecimal.ZERO : dto.getTeachYears());
        profile.setCity(dto.getCity());
        profile.setDistrict(dto.getDistrict());
        profile.setTeachMode(dto.getTeachMode());
        profile.setIntro(dto.getIntro());
        profile.setTeachStyle(dto.getTeachStyle());
        profile.setHourlyPrice(dto.getHourlyPrice());

        if (isNew) {
            teacherProfileMapper.insert(profile);
        } else {
            teacherProfileMapper.updateById(profile);
        }
        teacherCacheService.evict(profile.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAudit() {
        TeacherProfile profile = requireProfile();

        Long certCount = certificationMapper.selectCount(Wrappers.<TeacherCertification>lambdaQuery()
                .eq(TeacherCertification::getTeacherId, profile.getId()));
        if (certCount == null || certCount == 0) {
            throw new BizException(ResultCode.CERT_REQUIRED);
        }
        Long subjectCount = teacherSubjectMapper.selectCount(Wrappers.<TeacherSubject>lambdaQuery()
                .eq(TeacherSubject::getTeacherId, profile.getId()));
        if (subjectCount == null || subjectCount == 0) {
            throw new BizException(ResultCode.SUBJECT_REQUIRED);
        }

        if (Objects.equals(profile.getAuditStatus(), AuditStatusEnum.APPROVED.getCode())) {
            throw new BizException(ResultCode.TEACHER_AUDIT_DONE);
        }

        int times = profile.getAuditTimes() == null ? 1 : profile.getAuditTimes() + 1;
        teacherProfileMapper.update(null, Wrappers.<TeacherProfile>lambdaUpdate()
                .eq(TeacherProfile::getId, profile.getId())
                .set(TeacherProfile::getAuditStatus, AuditStatusEnum.PENDING.getCode())
                .set(TeacherProfile::getStatus, 0)
                .set(TeacherProfile::getSubmitTime, LocalDateTime.now())
                .set(TeacherProfile::getAuditTimes, times)
                .set(TeacherProfile::getAuditRemark, null));

        // 材料随之进入待审状态
        certificationMapper.update(null, Wrappers.<TeacherCertification>lambdaUpdate()
                .eq(TeacherCertification::getTeacherId, profile.getId())
                .set(TeacherCertification::getAuditStatus, AuditStatusEnum.PENDING.getCode())
                .set(TeacherCertification::getAuditRemark, null));

        teacherCacheService.evict(profile.getId());
        log.info("老师 {} 提交入驻审核，第 {} 次", profile.getId(), times);
    }

    @Override
    public List<TeacherSubjectVO> mySubjects() {
        TeacherProfile profile = findByUserId(SecurityUtils.getUserId());
        if (profile == null) {
            return Collections.emptyList();
        }
        return teacherSubjectMapper.selectVoByTeacherId(profile.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveMySubjects(List<TeacherSubjectDTO> list) {
        TeacherProfile profile = requireProfile();
        if (list == null || list.isEmpty()) {
            throw new BizException(ResultCode.SUBJECT_REQUIRED);
        }

        Set<Long> validSubjectIds = dictService.subjectOptions().stream()
                .map(DictOptionVO::getId).collect(Collectors.toSet());
        Set<Long> validGradeIds = dictService.gradeOptions().stream()
                .map(DictOptionVO::getId).collect(Collectors.toSet());

        Map<String, TeacherSubjectDTO> unique = new LinkedHashMap<>();
        for (TeacherSubjectDTO dto : list) {
            if (!validSubjectIds.contains(dto.getSubjectId()) || !validGradeIds.contains(dto.getGradeId())) {
                throw new BizException(ResultCode.PARAM_ERROR, "科目或年级不存在");
            }
            unique.put(dto.getSubjectId() + "-" + dto.getGradeId(), dto);
        }

        /* 课程正在使用的科目必须保留：保存科目是全量覆盖，如果老师漏勾了课程用到的科目，
           会出现「课程管理里有数学课、可教科目里没有数学」，家长按数学筛选就搜不到人。 */
        List<Course> activeCourses = courseMapper.selectList(Wrappers.<Course>lambdaQuery()
                .eq(Course::getTeacherId, profile.getId())
                .eq(Course::getStatus, 1));
        Map<String, BigDecimal> coursePrices = new LinkedHashMap<>();
        for (Course course : activeCourses) {
            BigDecimal price = course.getPrice() == null ? BigDecimal.ZERO : course.getPrice();
            coursePrices.merge(course.getSubjectId() + "-" + course.getGradeId(), price, BigDecimal::min);
        }
        for (Map.Entry<String, BigDecimal> entry : coursePrices.entrySet()) {
            if (unique.containsKey(entry.getKey())) {
                continue;
            }
            String[] parts = entry.getKey().split("-");
            TeacherSubjectDTO auto = new TeacherSubjectDTO();
            auto.setSubjectId(Long.valueOf(parts[0]));
            auto.setGradeId(Long.valueOf(parts[1]));
            auto.setPrice(entry.getValue());
            unique.put(entry.getKey(), auto);
            log.info("保存科目时补回课程引用：teacherId={}，{}", profile.getId(), entry.getKey());
        }

        // 配置型从表用物理删除，避免逻辑删除与唯一索引冲突
        teacherSubjectMapper.deletePhysicallyByTeacherId(profile.getId());

        BigDecimal minPrice = null;
        for (TeacherSubjectDTO dto : unique.values()) {
            TeacherSubject entity = new TeacherSubject();
            entity.setTeacherId(profile.getId());
            entity.setSubjectId(dto.getSubjectId());
            entity.setGradeId(dto.getGradeId());
            entity.setPrice(dto.getPrice());
            entity.setStatus(1);
            teacherSubjectMapper.insert(entity);
            if (minPrice == null || dto.getPrice().compareTo(minPrice) < 0) {
                minPrice = dto.getPrice();
            }
        }

        // 冗余最低价，供列表页按价格排序，避免每次聚合子表
        teacherProfileMapper.update(null, Wrappers.<TeacherProfile>lambdaUpdate()
                .eq(TeacherProfile::getId, profile.getId())
                .set(TeacherProfile::getHourlyPrice, minPrice));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addCertification(TeacherCertificationDTO dto) {
        TeacherProfile profile = requireProfile();
        Long count = certificationMapper.selectCount(Wrappers.<TeacherCertification>lambdaQuery()
                .eq(TeacherCertification::getTeacherId, profile.getId()));
        if (count != null && count >= MAX_CERTIFICATIONS) {
            throw new BizException(ResultCode.OPERATION_FAILED,
                    "最多上传 " + MAX_CERTIFICATIONS + " 份认证材料");
        }

        TeacherCertification entity = new TeacherCertification();
        entity.setTeacherId(profile.getId());
        entity.setCertType(dto.getCertType());
        entity.setCertName(StringUtils.hasText(dto.getCertName())
                ? dto.getCertName() : CertTypeEnum.descOf(dto.getCertType()));
        entity.setCertNo(dto.getCertNo());
        entity.setFileUrl(dto.getFileUrl());
        entity.setAuditStatus(AuditStatusEnum.PENDING.getCode());
        entity.setSort(count == null ? 0 : count.intValue());
        certificationMapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeCertification(Long certId) {
        TeacherProfile profile = requireProfile();
        TeacherCertification entity = certificationMapper.selectById(certId);
        if (entity == null) {
            throw new BizException(ResultCode.CERT_NOT_FOUND);
        }
        if (!entity.getTeacherId().equals(profile.getId())) {
            throw new BizException(ResultCode.FORBIDDEN, "只能删除自己的认证材料");
        }
        // 已通过审核的老师删除材料会破坏审核结果，要求先联系平台
        if (Objects.equals(profile.getAuditStatus(), AuditStatusEnum.APPROVED.getCode())) {
            throw new BizException(ResultCode.OPERATION_FAILED, "入驻已通过，如需更换材料请联系平台");
        }
        certificationMapper.deleteById(certId);
    }

    /* ==================== 管理端 ==================== */

    @Override
    public PageResult<TeacherAuditItemVO> pageAudits(Integer auditStatus, String keyword, PageQuery query) {
        Page<TeacherProfile> page = query.toPage();
        LambdaQueryWrapper<TeacherProfile> wrapper = Wrappers.lambdaQuery();
        if (auditStatus != null) {
            wrapper.eq(TeacherProfile::getAuditStatus, auditStatus);
        }
        // 只把「已提交过审核」的档案放进审核列表，草稿不出现
        wrapper.isNotNull(TeacherProfile::getSubmitTime);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(TeacherProfile::getRealName, keyword)
                    .or().like(TeacherProfile::getSchool, keyword));
        }
        wrapper.orderByDesc(TeacherProfile::getSubmitTime);

        Page<TeacherProfile> result = teacherProfileMapper.selectPage(page, wrapper);
        List<TeacherProfile> records = result.getRecords();
        if (records.isEmpty()) {
            return PageResult.empty(result.getCurrent(), result.getSize());
        }

        List<Long> teacherIds = records.stream().map(TeacherProfile::getId).collect(Collectors.toList());
        List<Long> userIds = records.stream().map(TeacherProfile::getUserId).distinct().collect(Collectors.toList());

        Map<Long, SysUser> userMap = sysUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity(), (a, b) -> a));
        Map<Long, Long> certCountMap = certificationMapper.selectList(Wrappers.<TeacherCertification>lambdaQuery()
                        .in(TeacherCertification::getTeacherId, teacherIds))
                .stream().collect(Collectors.groupingBy(TeacherCertification::getTeacherId, Collectors.counting()));
        /* 行内缩略图：每位老师取前 2 份材料，审核队列不用逐个点开抽屉 */
        Map<Long, List<String>> certThumbMap = certificationMapper.selectList(Wrappers.<TeacherCertification>lambdaQuery()
                        .in(TeacherCertification::getTeacherId, teacherIds)
                        .orderByAsc(TeacherCertification::getSort).orderByAsc(TeacherCertification::getId))
                .stream().collect(Collectors.groupingBy(TeacherCertification::getTeacherId,
                        Collectors.mapping(TeacherCertification::getFileUrl, Collectors.toList())));
        certThumbMap.replaceAll((id, urls) -> urls.stream().limit(2).collect(Collectors.toList()));
        Map<Long, Long> subjectCountMap = teacherSubjectMapper.selectList(Wrappers.<TeacherSubject>lambdaQuery()
                        .in(TeacherSubject::getTeacherId, teacherIds))
                .stream().collect(Collectors.groupingBy(TeacherSubject::getTeacherId, Collectors.counting()));

        List<TeacherAuditItemVO> items = new ArrayList<>(records.size());
        for (TeacherProfile profile : records) {
            TeacherAuditItemVO vo = new TeacherAuditItemVO();
            vo.setId(profile.getId());
            vo.setUserId(profile.getUserId());
            vo.setRealName(profile.getRealName());
            vo.setSchool(profile.getSchool());
            vo.setMajor(profile.getMajor());
            vo.setGradeLevelDesc(GradeLevelEnum.descOf(profile.getGradeLevel()));
            vo.setEducationStageDesc(EducationStageEnum.descOf(profile.getEducationStage()));
            vo.setCity(profile.getCity());
            vo.setTeachModeDesc(TeachModeEnum.descOf(profile.getTeachMode()));
            vo.setHourlyPrice(profile.getHourlyPrice());
            vo.setAuditStatus(profile.getAuditStatus());
            vo.setAuditStatusDesc(AuditStatusEnum.descOf(profile.getAuditStatus()));
            vo.setAuditRemark(profile.getAuditRemark());
            vo.setSubmitTime(profile.getSubmitTime());
            vo.setAuditTimes(profile.getAuditTimes());
            vo.setStatus(profile.getStatus());
            vo.setCertCount(certCountMap.getOrDefault(profile.getId(), 0L).intValue());
            vo.setCertThumbs(certThumbMap.getOrDefault(profile.getId(), new ArrayList<>()));
            vo.setSubjectCount(subjectCountMap.getOrDefault(profile.getId(), 0L).intValue());

            SysUser user = userMap.get(profile.getUserId());
            if (user != null) {
                vo.setNickname(user.getNickname());
                vo.setPhone(WebUtils.maskPhone(user.getPhone()));
            }
            items.add(vo);
        }

        PageResult<TeacherAuditItemVO> pageResult = new PageResult<>();
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNum(result.getCurrent());
        pageResult.setPageSize(result.getSize());
        pageResult.setRecords(items);
        return pageResult;
    }

    @Override
    public TeacherProfileVO detail(Long teacherId) {
        TeacherProfile profile = teacherProfileMapper.selectById(teacherId);
        if (profile == null) {
            throw new BizException(ResultCode.TEACHER_NOT_FOUND);
        }
        return toVO(profile, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long teacherId, boolean approved, String remark) {
        TeacherProfile profile = teacherProfileMapper.selectById(teacherId);
        if (profile == null) {
            throw new BizException(ResultCode.TEACHER_NOT_FOUND);
        }
        if (approved && Objects.equals(profile.getAuditStatus(), AuditStatusEnum.APPROVED.getCode())) {
            throw new BizException(ResultCode.TEACHER_AUDIT_DONE);
        }
        if (!approved && !StringUtils.hasText(remark)) {
            throw new BizException(ResultCode.AUDIT_REMARK_REQUIRED);
        }

        int auditStatus = approved ? AuditStatusEnum.APPROVED.getCode() : AuditStatusEnum.REJECTED.getCode();
        teacherProfileMapper.update(null, Wrappers.<TeacherProfile>lambdaUpdate()
                .eq(TeacherProfile::getId, teacherId)
                .set(TeacherProfile::getAuditStatus, auditStatus)
                .set(TeacherProfile::getStatus, approved ? 1 : 0)
                .set(TeacherProfile::getAuditorId, SecurityUtils.getUserId())
                .set(TeacherProfile::getAuditTime, LocalDateTime.now())
                .set(TeacherProfile::getAuditRemark, remark));

        certificationMapper.update(null, Wrappers.<TeacherCertification>lambdaUpdate()
                .eq(TeacherCertification::getTeacherId, teacherId)
                .set(TeacherCertification::getAuditStatus, auditStatus)
                .set(TeacherCertification::getAuditRemark, remark));

        teacherCacheService.evict(teacherId);
        log.info("老师 {} 审核{}，意见：{}", teacherId, approved ? "通过" : "驳回", remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleOnline(Long teacherId, boolean online) {
        TeacherProfile profile = teacherProfileMapper.selectById(teacherId);
        if (profile == null) {
            throw new BizException(ResultCode.TEACHER_NOT_FOUND);
        }
        if (!Objects.equals(profile.getAuditStatus(), AuditStatusEnum.APPROVED.getCode())) {
            throw new BizException(ResultCode.TEACHER_NOT_AUDITED);
        }
        teacherProfileMapper.update(null, Wrappers.<TeacherProfile>lambdaUpdate()
                .eq(TeacherProfile::getId, teacherId)
                .set(TeacherProfile::getStatus, online ? 1 : 0));
        teacherCacheService.evict(teacherId);
    }

    /* ==================== 私有方法 ==================== */

    private TeacherProfile findByUserId(Long userId) {
        return teacherProfileMapper.selectOne(Wrappers.<TeacherProfile>lambdaQuery()
                .eq(TeacherProfile::getUserId, userId));
    }

    private TeacherProfile requireProfile() {
        TeacherProfile profile = findByUserId(SecurityUtils.getUserId());
        if (profile == null) {
            throw new BizException(ResultCode.TEACHER_NOT_VERIFIED);
        }
        return profile;
    }

    private TeacherProfileVO toVO(TeacherProfile profile, boolean withDetails) {
        TeacherProfileVO vo = new TeacherProfileVO();
        vo.setId(profile.getId());
        vo.setUserId(profile.getUserId());
        vo.setRealName(profile.getRealName());
        vo.setGender(profile.getGender());
        vo.setGenderDesc(genderDesc(profile.getGender()));
        vo.setSchool(profile.getSchool());
        vo.setMajor(profile.getMajor());
        vo.setEnrollYear(profile.getEnrollYear());
        vo.setGradeLevel(profile.getGradeLevel());
        vo.setGradeLevelDesc(GradeLevelEnum.descOf(profile.getGradeLevel()));
        vo.setEducationStage(profile.getEducationStage());
        vo.setEducationStageDesc(EducationStageEnum.descOf(profile.getEducationStage()));
        vo.setIsNormalMajor(Objects.equals(profile.getIsNormalMajor(), 1));
        vo.setGaokaoProvince(profile.getGaokaoProvince());
        vo.setGaokaoScore(profile.getGaokaoScore());
        vo.setAdvantageDesc(profile.getAdvantageDesc());
        vo.setTeachYears(profile.getTeachYears());
        vo.setCity(profile.getCity());
        vo.setDistrict(profile.getDistrict());
        vo.setTeachMode(profile.getTeachMode());
        vo.setTeachModeDesc(TeachModeEnum.descOf(profile.getTeachMode()));
        vo.setIntro(profile.getIntro());
        vo.setTeachStyle(profile.getTeachStyle());
        vo.setHourlyPrice(profile.getHourlyPrice());
        vo.setRatingAvg(profile.getRatingAvg());
        vo.setRatingCount(profile.getRatingCount());
        vo.setOrderCount(profile.getOrderCount());
        vo.setAuditStatus(profile.getAuditStatus());
        vo.setAuditStatusDesc(AuditStatusEnum.descOf(profile.getAuditStatus()));
        vo.setAuditRemark(profile.getAuditRemark());
        vo.setSubmitTime(profile.getSubmitTime());
        vo.setAuditTime(profile.getAuditTime());
        vo.setAuditTimes(profile.getAuditTimes());
        vo.setDraft(profile.getSubmitTime() == null);
        vo.setStatus(profile.getStatus());
        vo.setStatusDesc(Objects.equals(profile.getStatus(), 1) ? "已上架" : "未上架");

        SysUser user = sysUserMapper.selectById(profile.getUserId());
        if (user != null) {
            vo.setNickname(user.getNickname());
            vo.setPhone(WebUtils.maskPhone(user.getPhone()));
        }

        if (withDetails) {
            List<TeacherCertification> certs = certificationMapper.selectList(
                    Wrappers.<TeacherCertification>lambdaQuery()
                            .eq(TeacherCertification::getTeacherId, profile.getId())
                            .orderByAsc(TeacherCertification::getSort));
            vo.setCertificates(certs.stream().map(this::toCertVO).collect(Collectors.toList()));
            vo.setSubjects(teacherSubjectMapper.selectVoByTeacherId(profile.getId()));
        }
        return vo;
    }

    private TeacherCertificationVO toCertVO(TeacherCertification entity) {
        TeacherCertificationVO vo = new TeacherCertificationVO();
        vo.setId(entity.getId());
        vo.setCertType(entity.getCertType());
        vo.setCertTypeDesc(CertTypeEnum.descOf(entity.getCertType()));
        vo.setCertName(entity.getCertName());
        vo.setCertNo(entity.getCertNo());
        vo.setFileUrl(entity.getFileUrl());
        vo.setAuditStatus(entity.getAuditStatus());
        vo.setAuditStatusDesc(AuditStatusEnum.descOf(entity.getAuditStatus()));
        vo.setAuditRemark(entity.getAuditRemark());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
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
}

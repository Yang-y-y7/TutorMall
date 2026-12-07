package com.example.tutormall.module.favorite.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tutormall.common.enums.EducationStageEnum;
import com.example.tutormall.common.enums.GradeLevelEnum;
import com.example.tutormall.common.enums.TeachModeEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.module.favorite.entity.Favorite;
import com.example.tutormall.module.favorite.mapper.FavoriteMapper;
import com.example.tutormall.module.favorite.service.FavoriteService;
import com.example.tutormall.module.teacher.entity.TeacherProfile;
import com.example.tutormall.module.teacher.mapper.TeacherProfileMapper;
import com.example.tutormall.module.teacher.vo.TeacherCardVO;
import com.example.tutormall.module.user.entity.SysUser;
import com.example.tutormall.module.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 收藏服务实现
 */
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggle(Long parentId, Long teacherId) {
        TeacherProfile teacher = teacherProfileMapper.selectById(teacherId);
        if (teacher == null) {
            throw new BizException(ResultCode.TEACHER_NOT_FOUND);
        }

        Favorite exists = favoriteMapper.selectOne(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getParentId, parentId)
                .eq(Favorite::getTeacherId, teacherId));
        if (exists != null) {
            favoriteMapper.deleteById(exists.getId());
            return false;
        }

        Favorite favorite = new Favorite();
        favorite.setParentId(parentId);
        favorite.setTeacherId(teacherId);
        try {
            favoriteMapper.insert(favorite);
        } catch (DuplicateKeyException e) {
            // 并发重复点击视为已收藏
            return true;
        }
        return true;
    }

    @Override
    public PageResult<TeacherCardVO> page(Long parentId, PageQuery query) {
        Page<Favorite> page = query.toPage();
        Page<Favorite> result = favoriteMapper.selectPage(page, Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getParentId, parentId)
                .orderByDesc(Favorite::getCreateTime));

        List<TeacherCardVO> records = new ArrayList<>();
        List<Long> teacherIds = result.getRecords().stream().map(Favorite::getTeacherId)
                .distinct().collect(Collectors.toList());
        if (!teacherIds.isEmpty()) {
            Map<Long, TeacherProfile> teacherMap = teacherProfileMapper.selectBatchIds(teacherIds).stream()
                    .collect(Collectors.toMap(TeacherProfile::getId, Function.identity(), (a, b) -> a));
            List<Long> userIds = teacherMap.values().stream().map(TeacherProfile::getUserId)
                    .filter(Objects::nonNull).distinct().collect(Collectors.toList());
            Map<Long, SysUser> userMap = userIds.isEmpty() ? Map.of()
                    : sysUserMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(SysUser::getId, Function.identity(), (a, b) -> a));

            for (Long teacherId : teacherIds) {
                TeacherProfile teacher = teacherMap.get(teacherId);
                if (teacher == null) {
                    continue;
                }
                TeacherCardVO vo = new TeacherCardVO();
                vo.setId(teacher.getId());
                vo.setUserId(teacher.getUserId());
                vo.setRealName(teacher.getRealName());
                vo.setSchool(teacher.getSchool());
                vo.setMajor(teacher.getMajor());
                vo.setGradeLevel(teacher.getGradeLevel());
                vo.setGradeLevelDesc(GradeLevelEnum.descOf(teacher.getGradeLevel()));
                vo.setEducationStage(teacher.getEducationStage());
                vo.setEducationStageDesc(EducationStageEnum.descOf(teacher.getEducationStage()));
                vo.setCity(teacher.getCity());
                vo.setDistrict(teacher.getDistrict());
                vo.setTeachMode(teacher.getTeachMode());
                vo.setTeachModeDesc(TeachModeEnum.descOf(teacher.getTeachMode()));
                vo.setHourlyPrice(teacher.getHourlyPrice());
                vo.setRatingAvg(teacher.getRatingAvg());
                vo.setRatingCount(teacher.getRatingCount());
                vo.setOrderCount(teacher.getOrderCount());
                vo.setTeachStyle(teacher.getTeachStyle());
                vo.setIntro(teacher.getIntro());
                SysUser user = userMap.get(teacher.getUserId());
                if (user != null) {
                    vo.setNickname(user.getNickname());
                    vo.setAvatar(user.getAvatar());
                }
                records.add(vo);
            }
        }

        PageResult<TeacherCardVO> pageResult = new PageResult<>();
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNum(result.getCurrent());
        pageResult.setPageSize(result.getSize());
        pageResult.setRecords(records);
        return pageResult;
    }

}

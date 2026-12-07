package com.example.tutormall.module.dict.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tutormall.common.constant.RedisKeyConstant;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.module.dict.dto.GradeDTO;
import com.example.tutormall.module.dict.dto.SubjectDTO;
import com.example.tutormall.module.dict.entity.SysGrade;
import com.example.tutormall.module.dict.entity.SysSubject;
import com.example.tutormall.module.dict.mapper.SysGradeMapper;
import com.example.tutormall.module.dict.mapper.SysSubjectMapper;
import com.example.tutormall.module.dict.service.DictService;
import com.example.tutormall.module.dict.vo.DictOptionVO;
import com.example.tutormall.module.dict.vo.GradeVO;
import com.example.tutormall.module.dict.vo.SubjectVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 字典服务实现
 * <p>字典是典型的「读极多、写极少」数据，用 Redis 整表缓存；
 * 任何写操作后立即删除缓存，保证下一次读回源到最新数据（Cache Aside）。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictServiceImpl implements DictService {

    private static final long OPTION_CACHE_HOURS = 12L;

    private final SysSubjectMapper sysSubjectMapper;
    private final SysGradeMapper sysGradeMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    /* ------------------------- 公开接口 ------------------------- */

    @Override
    public List<DictOptionVO> subjectOptions() {
        List<DictOptionVO> cached = readOptionsCache(RedisKeyConstant.DICT_SUBJECT);
        if (cached != null) {
            return cached;
        }
        List<DictOptionVO> options = sysSubjectMapper.selectList(Wrappers.<SysSubject>lambdaQuery()
                        .eq(SysSubject::getStatus, 1)
                        .orderByAsc(SysSubject::getSort))
                .stream()
                .map(item -> new DictOptionVO(item.getId(), item.getSubjectName(), null))
                .collect(Collectors.toList());
        writeOptionsCache(RedisKeyConstant.DICT_SUBJECT, options);
        return options;
    }

    @Override
    public List<DictOptionVO> gradeOptions() {
        List<DictOptionVO> cached = readOptionsCache(RedisKeyConstant.DICT_GRADE);
        if (cached != null) {
            return cached;
        }
        List<DictOptionVO> options = sysGradeMapper.selectList(Wrappers.<SysGrade>lambdaQuery()
                        .eq(SysGrade::getStatus, 1)
                        .orderByAsc(SysGrade::getSort))
                .stream()
                .map(item -> new DictOptionVO(item.getId(), item.getGradeName(), item.getStage()))
                .collect(Collectors.toList());
        writeOptionsCache(RedisKeyConstant.DICT_GRADE, options);
        return options;
    }

    /* ------------------------- 科目管理 ------------------------- */

    @Override
    public PageResult<SubjectVO> pageSubjects(String keyword, PageQuery query) {
        Page<SysSubject> page = query.toPage();
        LambdaQueryWrapper<SysSubject> wrapper = Wrappers.lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysSubject::getSubjectName, keyword)
                    .or().like(SysSubject::getSubjectCode, keyword));
        }
        wrapper.orderByAsc(SysSubject::getSort).orderByAsc(SysSubject::getId);
        return PageResult.of(sysSubjectMapper.selectPage(page, wrapper), this::toSubjectVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSubject(SubjectDTO dto) {
        /* 编码有唯一索引且不含 deleted：命中软删除记录时复活它，否则用户永远无法用回同一个编码 */
        SysSubject same = sysSubjectMapper.selectByCodeWithDeleted(dto.getSubjectCode());
        if (same != null) {
            if (same.getDeleted() == null || same.getDeleted() == 0) {
                throw new BizException(ResultCode.OPERATION_FAILED, "科目编码已存在");
            }
            same.setSubjectName(dto.getSubjectName());
            same.setIcon(dto.getIcon());
            same.setSort(dto.getSort() == null ? 0 : dto.getSort());
            same.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
            sysSubjectMapper.revive(same);
            evictSubjectCache();
            log.info("科目编码 {} 命中已删除记录，已复活 id={}", dto.getSubjectCode(), same.getId());
            return same.getId();
        }
        SysSubject entity = new SysSubject();
        entity.setSubjectName(dto.getSubjectName());
        entity.setSubjectCode(dto.getSubjectCode());
        entity.setIcon(dto.getIcon());
        entity.setSort(dto.getSort() == null ? 0 : dto.getSort());
        entity.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        sysSubjectMapper.insert(entity);
        evictSubjectCache();
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSubject(Long id, SubjectDTO dto) {
        SysSubject entity = sysSubjectMapper.selectById(id);
        if (entity == null) {
            throw new BizException(ResultCode.NOT_FOUND, "科目不存在");
        }
        Long exists = sysSubjectMapper.selectCount(Wrappers.<SysSubject>lambdaQuery()
                .eq(SysSubject::getSubjectCode, dto.getSubjectCode())
                .ne(SysSubject::getId, id));
        if (exists != null && exists > 0) {
            throw new BizException(ResultCode.OPERATION_FAILED, "科目编码已存在");
        }
        entity.setSubjectName(dto.getSubjectName());
        entity.setSubjectCode(dto.getSubjectCode());
        entity.setIcon(dto.getIcon());
        if (dto.getSort() != null) {
            entity.setSort(dto.getSort());
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
        sysSubjectMapper.updateById(entity);
        evictSubjectCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSubject(Long id) {
        if (sysSubjectMapper.selectById(id) == null) {
            throw new BizException(ResultCode.NOT_FOUND, "科目不存在");
        }
        sysSubjectMapper.deleteById(id);
        evictSubjectCache();
    }

    /* ------------------------- 年级管理 ------------------------- */

    @Override
    public PageResult<GradeVO> pageGrades(String keyword, Integer stage, PageQuery query) {
        Page<SysGrade> page = query.toPage();
        LambdaQueryWrapper<SysGrade> wrapper = Wrappers.lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysGrade::getGradeName, keyword)
                    .or().like(SysGrade::getGradeCode, keyword));
        }
        if (stage != null) {
            wrapper.eq(SysGrade::getStage, stage);
        }
        wrapper.orderByAsc(SysGrade::getSort).orderByAsc(SysGrade::getId);
        return PageResult.of(sysGradeMapper.selectPage(page, wrapper), this::toGradeVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createGrade(GradeDTO dto) {
        SysGrade same = sysGradeMapper.selectByCodeWithDeleted(dto.getGradeCode());
        if (same != null) {
            if (same.getDeleted() == null || same.getDeleted() == 0) {
                throw new BizException(ResultCode.OPERATION_FAILED, "年级编码已存在");
            }
            same.setGradeName(dto.getGradeName());
            same.setStage(dto.getStage());
            same.setSort(dto.getSort() == null ? 0 : dto.getSort());
            same.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
            sysGradeMapper.revive(same);
            evictGradeCache();
            log.info("年级编码 {} 命中已删除记录，已复活 id={}", dto.getGradeCode(), same.getId());
            return same.getId();
        }
        SysGrade entity = new SysGrade();
        entity.setGradeName(dto.getGradeName());
        entity.setGradeCode(dto.getGradeCode());
        entity.setStage(dto.getStage());
        entity.setSort(dto.getSort() == null ? 0 : dto.getSort());
        entity.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        sysGradeMapper.insert(entity);
        evictGradeCache();
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGrade(Long id, GradeDTO dto) {
        SysGrade entity = sysGradeMapper.selectById(id);
        if (entity == null) {
            throw new BizException(ResultCode.NOT_FOUND, "年级不存在");
        }
        Long exists = sysGradeMapper.selectCount(Wrappers.<SysGrade>lambdaQuery()
                .eq(SysGrade::getGradeCode, dto.getGradeCode())
                .ne(SysGrade::getId, id));
        if (exists != null && exists > 0) {
            throw new BizException(ResultCode.OPERATION_FAILED, "年级编码已存在");
        }
        entity.setGradeName(dto.getGradeName());
        entity.setGradeCode(dto.getGradeCode());
        entity.setStage(dto.getStage());
        if (dto.getSort() != null) {
            entity.setSort(dto.getSort());
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
        sysGradeMapper.updateById(entity);
        evictGradeCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGrade(Long id) {
        if (sysGradeMapper.selectById(id) == null) {
            throw new BizException(ResultCode.NOT_FOUND, "年级不存在");
        }
        sysGradeMapper.deleteById(id);
        evictGradeCache();
    }

    /* ------------------------- 私有方法 ------------------------- */

    private void evictSubjectCache() {
        redisTemplate.delete(RedisKeyConstant.DICT_SUBJECT);
        log.debug("已清除科目字典缓存");
    }

    private void evictGradeCache() {
        redisTemplate.delete(RedisKeyConstant.DICT_GRADE);
        log.debug("已清除年级字典缓存");
    }

    /**
     * 读缓存：任何反序列化异常都只降级为回源数据库，不能让缓存问题打断业务
     */
    @SuppressWarnings("unchecked")
    private List<DictOptionVO> readOptionsCache(String key) {
        try {
            Object cached = redisTemplate.opsForValue().get(key);
            if (cached instanceof List<?> list && !list.isEmpty()) {
                return (List<DictOptionVO>) list;
            }
        } catch (Exception e) {
            log.warn("字典缓存读取失败，删除该 key 并回源数据库，key={}", key, e);
            redisTemplate.delete(key);
        }
        return null;
    }

    private void writeOptionsCache(String key, List<DictOptionVO> options) {
        try {
            redisTemplate.opsForValue().set(key, options, OPTION_CACHE_HOURS, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("字典缓存写入失败，忽略，key={}", key, e);
        }
    }

    private SubjectVO toSubjectVO(SysSubject entity) {
        SubjectVO vo = new SubjectVO();
        vo.setId(entity.getId());
        vo.setSubjectName(entity.getSubjectName());
        vo.setSubjectCode(entity.getSubjectCode());
        vo.setIcon(entity.getIcon());
        vo.setSort(entity.getSort());
        vo.setStatus(entity.getStatus());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }

    private GradeVO toGradeVO(SysGrade entity) {
        GradeVO vo = new GradeVO();
        vo.setId(entity.getId());
        vo.setGradeName(entity.getGradeName());
        vo.setGradeCode(entity.getGradeCode());
        vo.setStage(entity.getStage());
        vo.setStageDesc(stageDesc(entity.getStage()));
        vo.setSort(entity.getSort());
        vo.setStatus(entity.getStatus());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }

    private String stageDesc(Integer stage) {
        if (stage == null) {
            return "";
        }
        return switch (stage) {
            case 1 -> "小学";
            case 2 -> "初中";
            case 3 -> "高中";
            default -> "";
        };
    }
}

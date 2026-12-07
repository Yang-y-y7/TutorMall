package com.example.tutormall.module.system.log.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.R;
import com.example.tutormall.module.system.log.entity.OperationLog;
import com.example.tutormall.module.system.log.mapper.OperationLogMapper;
import com.example.tutormall.module.system.log.vo.OperationLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端 - 操作日志
 */
@Tag(name = "15. 管理端-操作日志")
@RestController
@RequestMapping("/api/admin/logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminLogController {

    private final OperationLogMapper operationLogMapper;

    @Operation(summary = "操作日志列表")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('log:list')")
    @GetMapping
    public R<PageResult<OperationLogVO>> page(
            @Parameter(description = "模块名") @RequestParam(required = false) String module,
            @Parameter(description = "操作人或操作名关键字") @RequestParam(required = false) String keyword,
            @Parameter(description = "1 成功 0 失败") @RequestParam(required = false) Integer status,
            PageQuery query) {

        var wrapper = Wrappers.<OperationLog>lambdaQuery().orderByDesc(OperationLog::getId);
        if (StringUtils.hasText(module)) {
            wrapper.eq(OperationLog::getModule, module);
        }
        if (status != null) {
            wrapper.eq(OperationLog::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(OperationLog::getUserName, keyword)
                    .or().like(OperationLog::getOperation, keyword));
        }

        Page<OperationLog> page = query.toPage();
        IPage<OperationLog> result = operationLogMapper.selectPage(page, wrapper);
        List<OperationLogVO> records = result.getRecords().stream()
                .map(this::toVO).collect(Collectors.toList());

        PageResult<OperationLogVO> pageResult = new PageResult<>();
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNum(result.getCurrent());
        pageResult.setPageSize(result.getSize());
        pageResult.setRecords(records);
        return R.ok(pageResult);
    }

    private OperationLogVO toVO(OperationLog entity) {
        OperationLogVO vo = new OperationLogVO();
        vo.setId(entity.getId());
        vo.setUserId(entity.getUserId());
        vo.setUserName(entity.getUserName());
        vo.setModule(entity.getModule());
        vo.setOperation(entity.getOperation());
        vo.setRequestUri(entity.getRequestUri());
        vo.setRequestMethod(entity.getRequestMethod());
        vo.setRequestParam(entity.getRequestParam());
        vo.setIp(entity.getIp());
        vo.setCostTime(entity.getCostTime());
        vo.setStatus(entity.getStatus());
        vo.setStatusDesc(Objects.equals(entity.getStatus(), 1) ? "成功" : "失败");
        vo.setErrorMsg(entity.getErrorMsg());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }
}

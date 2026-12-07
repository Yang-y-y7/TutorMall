package com.example.tutormall.module.teacher.controller;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.annotation.Log;
import com.example.tutormall.common.result.R;
import com.example.tutormall.module.teacher.dto.TeacherAuditDTO;
import com.example.tutormall.module.teacher.service.TeacherService;
import com.example.tutormall.module.teacher.vo.TeacherAuditItemVO;
import com.example.tutormall.module.teacher.vo.TeacherProfileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端 - 老师入驻审核
 */
@Tag(name = "12. 管理端-老师审核")
@RestController
@RequestMapping("/api/admin/teacher")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminTeacherController {

    private final TeacherService teacherService;

    @Operation(summary = "审核列表", description = "只返回已提交过审核的档案，草稿不会出现")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('teacher:audit:list')")
    @GetMapping("/audits")
    public R<PageResult<TeacherAuditItemVO>> pageAudits(
            @Parameter(description = "审核状态：0 待审核 1 已通过 2 已驳回，不传为全部")
            @RequestParam(required = false) Integer auditStatus,
            @Parameter(description = "姓名或学校关键字") @RequestParam(required = false) String keyword,
            PageQuery query) {
        return R.ok(teacherService.pageAudits(auditStatus, keyword, query));
    }

    @Operation(summary = "老师入驻详情", description = "含认证材料与可教科目")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('teacher:audit:list')")
    @GetMapping("/{id}")
    public R<TeacherProfileVO> detail(@PathVariable Long id) {
        return R.ok(teacherService.detail(id));
    }

    @Operation(summary = "审核老师", description = "驳回时 remark 必填；通过后自动上架")
    @Log(module = "老师审核", operation = "审核入驻申请")
    @PostMapping("/{id}/audit")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('teacher:audit')")
    public R<Void> audit(@PathVariable Long id, @Valid @RequestBody TeacherAuditDTO dto) {
        teacherService.audit(id, dto.getApproved(), dto.getRemark());
        return R.ok(dto.getApproved() ? "已通过审核并上架" : "已驳回", null);
    }

    @Operation(summary = "老师上架 / 下架")
    @Log(module = "老师管理", operation = "上架或下架老师")
    @PostMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('teacher:toggle')")
    public R<Void> toggleStatus(@PathVariable Long id,
                                @Parameter(description = "true 上架，false 下架") @RequestParam boolean online) {
        teacherService.toggleOnline(id, online);
        return R.ok(online ? "已上架" : "已下架", null);
    }
}

package com.example.tutormall.module.teacher.controller;

import com.example.tutormall.common.result.R;
import com.example.tutormall.module.teacher.dto.TeacherCertificationDTO;
import com.example.tutormall.module.teacher.dto.TeacherProfileDTO;
import com.example.tutormall.module.teacher.dto.TeacherSubjectDTO;
import com.example.tutormall.module.teacher.service.TeacherService;
import com.example.tutormall.module.teacher.vo.TeacherProfileVO;
import com.example.tutormall.module.teacher.vo.TeacherSubjectVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 老师端 - 入驻与资料
 */
@Tag(name = "21. 老师端-入驻与资料")
@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TEACHER')")
public class TeacherController {

    private final TeacherService teacherService;

    @Operation(summary = "我的入驻资料", description = "尚未创建时 data 为 null，前端据此进入「填写资料」引导")
    @GetMapping("/profile")
    public R<TeacherProfileVO> myProfile() {
        return R.ok(teacherService.myProfile());
    }

    @Operation(summary = "保存入驻资料", description = "保存为草稿或修改已有资料，不影响已通过的审核状态")
    @PutMapping("/profile")
    public R<Void> saveProfile(@Valid @RequestBody TeacherProfileDTO dto) {
        teacherService.saveProfile(dto);
        return R.ok("保存成功", null);
    }

    @Operation(summary = "提交审核", description = "需至少 1 份认证材料与 1 条可教科目定价")
    @PostMapping("/profile/submit")
    public R<Void> submitAudit() {
        teacherService.submitAudit();
        return R.ok("已提交审核，请等待平台处理", null);
    }

    @Operation(summary = "我的可教科目与定价")
    @GetMapping("/subjects")
    public R<List<TeacherSubjectVO>> mySubjects() {
        return R.ok(teacherService.mySubjects());
    }

    @Operation(summary = "保存可教科目与定价", description = "全量覆盖：传入的列表即为最终结果")
    @PutMapping("/subjects")
    public R<Void> saveMySubjects(@Valid @RequestBody List<TeacherSubjectDTO> list) {
        teacherService.saveMySubjects(list);
        return R.ok("保存成功", null);
    }

    @Operation(summary = "新增认证材料", description = "先调用 /api/file/upload 上传文件，再把返回的 url 传进来")
    @PostMapping("/certifications")
    public R<Long> addCertification(@Valid @RequestBody TeacherCertificationDTO dto) {
        return R.ok("上传成功", teacherService.addCertification(dto));
    }

    @Operation(summary = "删除认证材料")
    @DeleteMapping("/certifications/{id}")
    public R<Void> removeCertification(@PathVariable Long id) {
        teacherService.removeCertification(id);
        return R.ok("已删除", null);
    }
}

package com.example.tutormall.module.student.controller;

import com.example.tutormall.common.result.R;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.module.student.dto.StudentProfileDTO;
import com.example.tutormall.module.student.service.StudentService;
import com.example.tutormall.module.student.vo.StudentProfileVO;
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
 * 家长端 - 学员档案
 */
@Tag(name = "20. 家长端-学员档案")
@RestController
@RequestMapping("/api/parent/students")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PARENT')")
public class ParentStudentController {

    private final StudentService studentService;

    @Operation(summary = "我的学员列表", description = "默认学员排在最前")
    @GetMapping
    public R<List<StudentProfileVO>> list() {
        return R.ok(studentService.listByParent(SecurityUtils.getUserId()));
    }

    @Operation(summary = "学员详情")
    @GetMapping("/{id}")
    public R<StudentProfileVO> detail(@PathVariable Long id) {
        return R.ok(studentService.getById(SecurityUtils.getUserId(), id));
    }

    @Operation(summary = "新增学员", description = "一个家长最多 5 个学员，第一个自动设为默认")
    @PostMapping
    public R<Long> create(@Valid @RequestBody StudentProfileDTO dto) {
        return R.ok("新增成功", studentService.create(SecurityUtils.getUserId(), dto));
    }

    @Operation(summary = "编辑学员")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody StudentProfileDTO dto) {
        studentService.update(SecurityUtils.getUserId(), id, dto);
        return R.ok("保存成功", null);
    }

    @Operation(summary = "删除学员", description = "删除默认学员后，剩余第一个自动成为默认")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        studentService.delete(SecurityUtils.getUserId(), id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "设为默认学员")
    @PutMapping("/{id}/default")
    public R<Void> setDefault(@PathVariable Long id) {
        studentService.setDefault(SecurityUtils.getUserId(), id);
        return R.ok("设置成功", null);
    }
}

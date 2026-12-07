package com.example.tutormall.module.course.controller;

import com.example.tutormall.common.annotation.Log;
import com.example.tutormall.common.result.R;
import com.example.tutormall.module.course.dto.CourseDTO;
import com.example.tutormall.module.course.service.CourseService;
import com.example.tutormall.module.course.vo.CourseVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 老师端 - 课程管理
 */
@Tag(name = "22. 老师端-课程管理")
@RestController
@RequestMapping("/api/teacher/courses")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TEACHER')")
public class TeacherCourseController {

    private final CourseService courseService;

    @Operation(summary = "我的课程列表")
    @GetMapping
    public R<List<CourseVO>> list() {
        return R.ok(courseService.myCourses());
    }

    @Operation(summary = "新增课程")
    @Log(module = "课程管理", operation = "新增课程")
    @PostMapping
    public R<Long> create(@Valid @RequestBody CourseDTO dto) {
        return R.ok("新增成功", courseService.create(dto));
    }

    @Operation(summary = "编辑课程")
    @Log(module = "课程管理", operation = "编辑课程")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody CourseDTO dto) {
        courseService.update(id, dto);
        return R.ok("保存成功", null);
    }

    @Operation(summary = "删除课程", description = "存在已锁定或已预约时段时不允许删除")
    @Log(module = "课程管理", operation = "删除课程")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "课程上架 / 下架")
    @Log(module = "课程管理", operation = "课程上下架")
    @PostMapping("/{id}/status")
    public R<Void> toggleStatus(@PathVariable Long id,
                                @Parameter(description = "true 上架，false 下架") @RequestParam boolean online) {
        courseService.toggleStatus(id, online);
        return R.ok(online ? "已上架" : "已下架", null);
    }
}

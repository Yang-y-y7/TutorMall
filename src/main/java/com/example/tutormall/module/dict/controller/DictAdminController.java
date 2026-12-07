package com.example.tutormall.module.dict.controller;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.annotation.Log;
import com.example.tutormall.common.result.R;
import com.example.tutormall.module.dict.dto.GradeDTO;
import com.example.tutormall.module.dict.dto.SubjectDTO;
import com.example.tutormall.module.dict.service.DictService;
import com.example.tutormall.module.dict.vo.GradeVO;
import com.example.tutormall.module.dict.vo.SubjectVO;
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

/**
 * 管理端字典维护
 */
@Tag(name = "10. 管理端-字典管理")
@RestController
@RequestMapping("/api/admin/dict")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DictAdminController {

    private final DictService dictService;

    @Operation(summary = "科目分页列表")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('dict:list')")
    @GetMapping("/subjects")
    public R<PageResult<SubjectVO>> pageSubjects(
            @Parameter(description = "名称或编码关键字") @RequestParam(required = false) String keyword,
            PageQuery query) {
        return R.ok(dictService.pageSubjects(keyword, query));
    }

    @Operation(summary = "新增科目")
    @Log(module = "字典管理", operation = "新增科目")
    @PostMapping("/subjects")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('dict:add')")
    public R<Long> createSubject(@Valid @RequestBody SubjectDTO dto) {
        return R.ok("新增成功", dictService.createSubject(dto));
    }

    @Operation(summary = "编辑科目")
    @Log(module = "字典管理", operation = "编辑科目")
    @PutMapping("/subjects/{id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('dict:edit')")
    public R<Void> updateSubject(@PathVariable Long id, @Valid @RequestBody SubjectDTO dto) {
        dictService.updateSubject(id, dto);
        return R.ok("保存成功", null);
    }

    @Operation(summary = "删除科目")
    @Log(module = "字典管理", operation = "删除科目")
    @DeleteMapping("/subjects/{id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('dict:delete')")
    public R<Void> deleteSubject(@PathVariable Long id) {
        dictService.deleteSubject(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "年级分页列表")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('dict:list')")
    @GetMapping("/grades")
    public R<PageResult<GradeVO>> pageGrades(
            @Parameter(description = "名称或编码关键字") @RequestParam(required = false) String keyword,
            @Parameter(description = "学段：1 小学 2 初中 3 高中") @RequestParam(required = false) Integer stage,
            PageQuery query) {
        return R.ok(dictService.pageGrades(keyword, stage, query));
    }

    @Operation(summary = "新增年级")
    @Log(module = "字典管理", operation = "新增年级")
    @PostMapping("/grades")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('dict:add')")
    public R<Long> createGrade(@Valid @RequestBody GradeDTO dto) {
        return R.ok("新增成功", dictService.createGrade(dto));
    }

    @Operation(summary = "编辑年级")
    @Log(module = "字典管理", operation = "编辑年级")
    @PutMapping("/grades/{id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('dict:edit')")
    public R<Void> updateGrade(@PathVariable Long id, @Valid @RequestBody GradeDTO dto) {
        dictService.updateGrade(id, dto);
        return R.ok("保存成功", null);
    }

    @Operation(summary = "删除年级")
    @Log(module = "字典管理", operation = "删除年级")
    @DeleteMapping("/grades/{id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('dict:delete')")
    public R<Void> deleteGrade(@PathVariable Long id) {
        dictService.deleteGrade(id);
        return R.ok("删除成功", null);
    }
}

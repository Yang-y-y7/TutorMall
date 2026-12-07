package com.example.tutormall.module.dict.controller;

import com.example.tutormall.common.result.R;
import com.example.tutormall.module.dict.service.DictService;
import com.example.tutormall.module.dict.vo.DictOptionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 字典公开接口：前端下拉框用，无需登录
 */
@Tag(name = "02. 字典（公开）")
@RestController
@RequestMapping("/api/dict")
@RequiredArgsConstructor
public class DictController {

    private final DictService dictService;

    @Operation(summary = "科目下拉列表", description = "只返回启用状态的科目，结果缓存 12 小时")
    @GetMapping("/subjects")
    public R<List<DictOptionVO>> subjects() {
        return R.ok(dictService.subjectOptions());
    }

    @Operation(summary = "年级下拉列表", description = "只返回启用状态的年级，含学段字段")
    @GetMapping("/grades")
    public R<List<DictOptionVO>> grades() {
        return R.ok(dictService.gradeOptions());
    }
}

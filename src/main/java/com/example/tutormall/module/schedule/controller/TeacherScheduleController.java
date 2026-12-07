package com.example.tutormall.module.schedule.controller;

import com.example.tutormall.common.annotation.Log;
import com.example.tutormall.common.result.R;
import com.example.tutormall.module.schedule.dto.ScheduleBatchDTO;
import com.example.tutormall.module.schedule.dto.ScheduleSingleDTO;
import com.example.tutormall.module.schedule.service.ScheduleService;
import com.example.tutormall.module.schedule.vo.BatchResultVO;
import com.example.tutormall.module.schedule.vo.ScheduleVO;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

/**
 * 老师端 - 排课
 */
@Tag(name = "23. 老师端-排课")
@RestController
@RequestMapping("/api/teacher/schedules")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TEACHER')")
public class TeacherScheduleController {

    private final ScheduleService scheduleService;

    @Operation(summary = "按周批量排课", description = "按「日期范围 + 星期 + 每天时段」批量生成，重叠的时段自动跳过")
    @Log(module = "排课", operation = "批量排课")
    @PostMapping("/batch")
    public R<BatchResultVO> batchCreate(@Valid @RequestBody ScheduleBatchDTO dto) {
        BatchResultVO result = scheduleService.batchCreate(dto);
        return R.ok("本次生成 " + result.getCreated() + " 个时段，跳过 " + result.getSkipped() + " 个", result);
    }

    @Operation(summary = "新增单个时段")
    @PostMapping
    public R<Long> createSingle(@Valid @RequestBody ScheduleSingleDTO dto) {
        return R.ok("新增成功", scheduleService.createSingle(dto));
    }

    @Operation(summary = "按月查看排课", description = "month 格式 yyyy-MM，不传则取当前月")
    @GetMapping
    public R<List<ScheduleVO>> calendar(
            @Parameter(description = "月份，格式 yyyy-MM") @RequestParam(required = false) String month) {
        String target = (month == null || month.isBlank()) ? YearMonth.now().toString() : month;
        return R.ok(scheduleService.monthCalendar(target));
    }

    @Operation(summary = "删除时段", description = "只有可约或已停用的时段可以删除")
    @Log(module = "排课", operation = "删除时段")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        scheduleService.deleteSchedule(id);
        return R.ok("删除成功", null);
    }

    @Operation(summary = "启用 / 停用时段")
    @PostMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id,
                                @Parameter(description = "true 启用，false 停用") @RequestParam boolean enabled) {
        scheduleService.updateStatus(id, enabled);
        return R.ok(enabled ? "已启用" : "已停用", null);
    }
}

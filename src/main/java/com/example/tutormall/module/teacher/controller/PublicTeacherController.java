package com.example.tutormall.module.teacher.controller;

import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.R;
import com.example.tutormall.module.schedule.service.ScheduleService;
import com.example.tutormall.module.schedule.vo.DaySlotsVO;
import com.example.tutormall.module.teacher.dto.TeacherSearchQuery;
import com.example.tutormall.module.teacher.service.TeacherSearchService;
import com.example.tutormall.module.teacher.vo.TeacherCardVO;
import com.example.tutormall.module.teacher.vo.TeacherHomeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 家长端 - 找老师（公开接口，未登录也可浏览）
 */
@Tag(name = "30. 家长端-找老师")
@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
public class PublicTeacherController {

    private final TeacherSearchService teacherSearchService;
    private final ScheduleService scheduleService;

    @Operation(summary = "老师列表", description = "支持关键字、科目、年级、城市、授课方式、价格区间与排序")
    @GetMapping
    public R<PageResult<TeacherCardVO>> search(TeacherSearchQuery query) {
        return R.ok(teacherSearchService.search(query));
    }

    @Operation(summary = "本周热门老师", description = "基于浏览量的 Redis ZSet 周榜，榜单为空时按评分兜底")
    @GetMapping("/hot")
    public R<List<TeacherCardVO>> hot(
            @Parameter(description = "数量，默认 6") @RequestParam(defaultValue = "6") int limit) {
        return R.ok(teacherSearchService.hotTeachers(Math.min(Math.max(limit, 1), 20)));
    }

    @Operation(summary = "老师主页", description = "档案、认证材料、课程、近 14 天可约时段、最近评价")
    @GetMapping("/{id}")
    public R<TeacherHomeVO> home(@PathVariable Long id) {
        return R.ok(teacherSearchService.home(id));
    }

    @Operation(summary = "老师可约时段", description = "按天分组，默认查询未来 14 天")
    @GetMapping("/{id}/schedules")
    public R<List<DaySlotsVO>> schedules(@PathVariable Long id,
                                         @Parameter(description = "查询天数，最大 60") 
                                         @RequestParam(defaultValue = "14") int days) {
        return R.ok(scheduleService.availableSlots(id, days));
    }
}

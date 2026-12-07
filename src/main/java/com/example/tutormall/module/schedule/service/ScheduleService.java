package com.example.tutormall.module.schedule.service;

import com.example.tutormall.module.schedule.dto.ScheduleBatchDTO;
import com.example.tutormall.module.schedule.dto.ScheduleSingleDTO;
import com.example.tutormall.module.schedule.vo.BatchResultVO;
import com.example.tutormall.module.schedule.vo.DaySlotsVO;
import com.example.tutormall.module.schedule.vo.ScheduleVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 排课服务
 */
public interface ScheduleService {

    /* -------- 老师端 -------- */

    BatchResultVO batchCreate(ScheduleBatchDTO dto);

    Long createSingle(ScheduleSingleDTO dto);

    void deleteSchedule(Long scheduleId);

    void updateStatus(Long scheduleId, boolean enabled);

    List<ScheduleVO> monthCalendar(String month);

    /* -------- 家长端 -------- */

    List<DaySlotsVO> availableSlots(Long teacherId, int days);

    /* -------- 供订单流程调用 -------- */

    /** 抢占时段，返回 false 表示已被他人抢走 */
    boolean tryLock(Long scheduleId, Long orderId, LocalDateTime lockExpire);

    void confirmBooked(Long scheduleId, Long orderId);

    void releaseBySchedule(Long scheduleId);

    void markFinished(Long scheduleId);

    /** 释放所有「已锁定但超过锁定期」的时段，返回释放条数 */
    int releaseExpiredLocks();
}

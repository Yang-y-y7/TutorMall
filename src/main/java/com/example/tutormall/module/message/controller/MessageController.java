package com.example.tutormall.module.message.controller;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.R;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.module.message.service.MessageService;
import com.example.tutormall.module.message.vo.MessageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 站内消息（三端通用）
 */
@Tag(name = "04. 站内消息")
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @Operation(summary = "消息列表")
    @GetMapping
    public R<PageResult<MessageVO>> page(
            @Parameter(description = "消息类型：1系统 2订单 3审核 4退款 5评价 6公告 7聊天")
            @RequestParam(required = false) Integer type,
            PageQuery query) {
        return R.ok(messageService.page(query, type));
    }

    @Operation(summary = "未读消息数")
    @GetMapping("/unread-count")
    public R<Long> unreadCount() {
        return R.ok(messageService.unreadCount(SecurityUtils.getUserId()));
    }

    @Operation(summary = "标记单条已读")
    @PostMapping("/{id}/read")
    public R<Void> markRead(@PathVariable Long id) {
        messageService.markRead(id);
        return R.ok("已读", null);
    }

    @Operation(summary = "全部标记已读")
    @PostMapping("/read-all")
    public R<Void> markAllRead() {
        messageService.markAllRead(SecurityUtils.getUserId());
        return R.ok("已全部标记为已读", null);
    }
}

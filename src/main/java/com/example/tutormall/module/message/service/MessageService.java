package com.example.tutormall.module.message.service;

import com.example.tutormall.common.enums.MessageTypeEnum;
import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.module.message.vo.MessageVO;

/**
 * 站内消息服务
 */
public interface MessageService {

    /**
     * 发送站内消息（失败不影响主流程，由实现方吞掉异常并记日志）
     */
    void send(Long userId, MessageTypeEnum type, String title, String content, Long bizId, String bizType);

    PageResult<MessageVO> page(PageQuery query, Integer type);

    Long unreadCount(Long userId);

    void markRead(Long messageId);

    void markAllRead(Long userId);
}

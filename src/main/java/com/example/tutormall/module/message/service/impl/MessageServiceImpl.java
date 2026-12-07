package com.example.tutormall.module.message.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tutormall.common.enums.MessageTypeEnum;
import com.example.tutormall.common.exception.BizException;
import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.common.result.ResultCode;
import com.example.tutormall.common.utils.SecurityUtils;
import com.example.tutormall.common.websocket.MessageWebSocketHandler;
import com.example.tutormall.module.message.entity.Message;
import com.example.tutormall.module.message.mapper.MessageMapper;
import com.example.tutormall.module.message.service.MessageService;
import com.example.tutormall.module.message.vo.MessageVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 站内消息实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;
    private final MessageWebSocketHandler webSocketHandler;

    @Override
    public void send(Long userId, MessageTypeEnum type, String title, String content,
                     Long bizId, String bizType) {
        if (userId == null) {
            return;
        }
        try {
            Message message = new Message();
            message.setUserId(userId);
            message.setType(type.getCode());
            message.setTitle(title);
            message.setContent(content);
            message.setBizId(bizId);
            message.setBizType(bizType);
            message.setIsRead(0);
            message.setSendChannel(1);
            messageMapper.insert(message);

            // 在线用户实时推送，离线用户下次进入消息页仍能看到
            Long unread = unreadCount(userId);
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("type", "message");
            payload.put("id", message.getId());
            payload.put("messageType", type.getCode());
            payload.put("title", title);
            payload.put("content", content);
            payload.put("unread", unread);
            webSocketHandler.push(userId, payload);
        } catch (Exception e) {
            // 通知失败不能影响下单、支付等主流程
            log.warn("站内消息发送失败，userId={}，title={}", userId, title, e);
        }
    }

    @Override
    public PageResult<MessageVO> page(PageQuery query, Integer type) {
        Long userId = SecurityUtils.getUserId();
        Page<Message> page = query.toPage();
        var wrapper = Wrappers.<Message>lambdaQuery()
                .eq(Message::getUserId, userId)
                .orderByDesc(Message::getCreateTime);
        if (type != null) {
            wrapper.eq(Message::getType, type);
        }
        Page<Message> result = messageMapper.selectPage(page, wrapper);
        List<MessageVO> records = result.getRecords().stream().map(this::toVO).collect(Collectors.toList());

        PageResult<MessageVO> pageResult = new PageResult<>();
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNum(result.getCurrent());
        pageResult.setPageSize(result.getSize());
        pageResult.setRecords(records);
        return pageResult;
    }

    @Override
    public Long unreadCount(Long userId) {
        Long count = messageMapper.selectCount(Wrappers.<Message>lambdaQuery()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, 0));
        return count == null ? 0L : count;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markRead(Long messageId) {
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BizException(ResultCode.NOT_FOUND, "消息不存在");
        }
        if (!Objects.equals(message.getUserId(), SecurityUtils.getUserId())) {
            throw new BizException(ResultCode.FORBIDDEN, "只能操作自己的消息");
        }
        if (Objects.equals(message.getIsRead(), 1)) {
            return;
        }
        message.setIsRead(1);
        message.setReadTime(LocalDateTime.now());
        messageMapper.updateById(message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllRead(Long userId) {
        messageMapper.markAllRead(userId);
    }

    private MessageVO toVO(Message entity) {
        MessageVO vo = new MessageVO();
        vo.setId(entity.getId());
        vo.setType(entity.getType());
        vo.setTypeDesc(MessageTypeEnum.descOf(entity.getType()));
        vo.setTitle(entity.getTitle());
        vo.setContent(entity.getContent());
        vo.setBizId(entity.getBizId());
        vo.setBizType(entity.getBizType());
        vo.setIsRead(Objects.equals(entity.getIsRead(), 1));
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }
}

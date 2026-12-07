package com.example.tutormall.module.message.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.tutormall.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 站内消息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("message")
public class Message extends BaseEntity {

    private Long userId;

    /** 1系统 2订单 3审核 4退款 5评价 6公告 7聊天 */
    private Integer type;

    private String title;

    private String content;

    private Long bizId;

    private String bizType;

    private Integer isRead;

    private LocalDateTime readTime;

    /** 1站内 2短信 3邮件 */
    private Integer sendChannel;
}

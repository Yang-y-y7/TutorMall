package com.example.tutormall.module.message.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "站内消息")
public class MessageVO implements Serializable {

    private Long id;

    private Integer type;

    @Schema(description = "消息类型描述")
    private String typeDesc;

    private String title;

    private String content;

    @Schema(description = "业务ID，前端用于跳转")
    private Long bizId;

    private String bizType;

    private Boolean isRead;

    private LocalDateTime createTime;
}

package com.example.tutormall.module.system.log.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "操作日志")
public class OperationLogVO implements Serializable {

    private Long id;

    private Long userId;

    private String userName;

    private String module;

    private String operation;

    private String requestUri;

    private String requestMethod;

    private String requestParam;

    private String ip;

    @Schema(description = "耗时（毫秒）")
    private Long costTime;

    private Integer status;

    @Schema(description = "结果描述")
    private String statusDesc;

    private String errorMsg;

    private LocalDateTime createTime;
}

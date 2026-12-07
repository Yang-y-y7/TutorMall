package com.example.tutormall.module.system.log.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 后台操作日志
 */
@Data
@TableName("operation_log")
public class OperationLog implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String userName;

    private String module;

    private String operation;

    private String method;

    private String requestUri;

    private String requestMethod;

    private String requestParam;

    private String responseResult;

    private String ip;

    private Long costTime;

    /** 0失败 1成功 */
    private Integer status;

    private String errorMsg;

    private LocalDateTime createTime;
}

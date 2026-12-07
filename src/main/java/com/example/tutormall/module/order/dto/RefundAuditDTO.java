package com.example.tutormall.module.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "退款审核参数")
public class RefundAuditDTO {

    @Schema(description = "是否同意退款", example = "true")
    @NotNull(message = "请选择审核结果")
    private Boolean approved;

    @Schema(description = "审核意见，驳回时必填", example = "已与家长确认，全额退款")
    @Size(max = 255, message = "审核意见不能超过 255 个字符")
    private String remark;
}

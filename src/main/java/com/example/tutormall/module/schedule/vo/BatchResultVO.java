package com.example.tutormall.module.schedule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "批量排课结果")
public class BatchResultVO implements Serializable {

    @Schema(description = "成功创建数量")
    private Integer created;

    @Schema(description = "因重叠或已存在而跳过的数量")
    private Integer skipped;

    public BatchResultVO(Integer created, Integer skipped) {
        this.created = created;
        this.skipped = skipped;
    }
}

package com.example.tutormall.module.dict.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 下拉选项：给前端 select / 级联选择器使用
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "字典下拉选项")
public class DictOptionVO implements Serializable {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "学段，仅年级有值")
    private Integer stage;
}

package com.example.tutormall.common.result;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分页入参基类：所有分页查询 DTO 继承本类
 */
@Data
@Schema(description = "分页请求参数")
public class PageQuery {

    /** 单页最大条数，防止一次拖走全表 */
    public static final long MAX_PAGE_SIZE = 100L;

    @Schema(description = "页码，从 1 开始", example = "1")
    private Long pageNum = 1L;

    @Schema(description = "每页条数，最大 100", example = "10")
    private Long pageSize = 10L;

    public <T> Page<T> toPage() {
        long current = (pageNum == null || pageNum < 1) ? 1L : pageNum;
        long size = (pageSize == null || pageSize < 1) ? 10L : pageSize;
        size = Math.min(size, MAX_PAGE_SIZE);
        return new Page<>(current, size);
    }
}

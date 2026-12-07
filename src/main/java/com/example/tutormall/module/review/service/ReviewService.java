package com.example.tutormall.module.review.service;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.module.review.dto.ReviewDTO;
import com.example.tutormall.module.review.vo.ReviewVO;

/**
 * 评价服务
 */
public interface ReviewService {

    Long create(Long parentId, ReviewDTO dto);

    PageResult<ReviewVO> myReviews(Long parentId, PageQuery query);

    /** 老师查看自己收到的评价（入参是登录用户 ID，内部换算为老师档案 ID） */
    PageResult<ReviewVO> teacherReviews(Long teacherUserId, PageQuery query);

    void reply(Long teacherUserId, Long reviewId, String content);

    /* ---------- 管理端 ---------- */

    PageResult<ReviewVO> adminPage(String keyword, Integer status, PageQuery query);

    /**
     * 隐藏 / 恢复评价，并重算老师评分
     */
    void updateStatus(Long reviewId, boolean visible);
}

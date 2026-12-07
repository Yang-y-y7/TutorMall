package com.example.tutormall.module.favorite.service;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.module.teacher.vo.TeacherCardVO;

/**
 * 收藏服务
 */
public interface FavoriteService {

    /**
     * 切换收藏状态
     *
     * @return true 表示当前已收藏
     */
    boolean toggle(Long parentId, Long teacherId);

    PageResult<TeacherCardVO> page(Long parentId, PageQuery query);

}

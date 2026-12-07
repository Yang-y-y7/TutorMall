package com.example.tutormall.module.order.service;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.module.order.vo.RefundVO;

/**
 * 退款服务
 */
public interface RefundService {

    /** 家长主动取消已支付订单，按时间规则计算违约金 */
    Long applyByParent(Long orderId, String reason);

    /** 老师拒单或取消已支付订单，全额退款，进入管理员审核 */
    Long applyByTeacher(Long orderId, String reason, Long teacherUserId);

    PageResult<RefundVO> adminPage(Integer status, PageQuery query);

    RefundVO detail(Long refundId);

    void audit(Long refundId, boolean approved, String remark);

    RefundVO getByOrderId(Long orderId);
}

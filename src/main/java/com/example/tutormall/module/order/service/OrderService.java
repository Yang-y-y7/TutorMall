package com.example.tutormall.module.order.service;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.module.order.dto.OrderCreateDTO;
import com.example.tutormall.module.order.vo.OrderDetailVO;
import com.example.tutormall.module.order.vo.OrderVO;

/**
 * 订单服务
 */
public interface OrderService {

    /* ---------------- 家长端 ---------------- */

    /** 获取下单幂等令牌，10 分钟内只能成功提交一次 */
    String createOrderToken();

    Long createOrder(OrderCreateDTO dto);

    PageResult<OrderVO> parentOrders(Integer status, PageQuery query);

    void cancelByParent(Long orderId, String reason);

    void confirmByParent(Long orderId);

    /* ---------------- 老师端 ---------------- */

    PageResult<OrderVO> teacherOrders(Integer status, PageQuery query);

    void confirmByTeacher(Long orderId);

    void rejectByTeacher(Long orderId, String reason);

    void startService(Long orderId);

    void endService(Long orderId);

    /* ---------------- 管理端 ---------------- */

    PageResult<OrderVO> adminOrders(Integer status, String keyword, PageQuery query);

    void adminClose(Long orderId, String reason);

    /* ---------------- 详情与定时任务 ---------------- */

    OrderDetailVO detail(Long orderId);

    /** 关闭单个超时订单，供延迟队列消费 */
    void closeTimeoutOrder(String orderNo);

    /** 扫描并关闭超时订单，返回处理条数 */
    int closeExpiredOrders(int limit);

    /** 扫描并自动确认到期订单，返回处理条数 */
    int autoConfirmExpired(int limit);

    /** 自动确认单笔订单（独立事务，供定时任务逐单调用） */
    void autoConfirmOne(Long orderId);
}

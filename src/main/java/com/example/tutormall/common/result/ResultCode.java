package com.example.tutormall.common.result;

import lombok.Getter;

/**
 * 错误码规范：
 * 1xxx 通用 / 2xxx 用户 / 3xxx 老师 / 4xxx 课程时段 / 5xxx 订单 / 6xxx 支付退款 / 7xxx 文件
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),

    /* ---------- 通用 ---------- */
    PARAM_ERROR(1001, "参数校验失败"),
    UNAUTHORIZED(1002, "未登录或登录已过期"),
    FORBIDDEN(1003, "没有操作权限"),
    REPEAT_SUBMIT(1004, "请勿重复提交"),
    NOT_FOUND(1005, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(1006, "请求方式不支持"),
    SYSTEM_ERROR(1007, "系统繁忙，请稍后再试"),
    OPERATION_FAILED(1008, "操作失败"),
    RATE_LIMITED(1009, "操作过于频繁，请稍后再试"),

    /* ---------- 用户 ---------- */
    USER_NOT_FOUND(2001, "用户不存在"),
    PASSWORD_ERROR(2002, "账号或密码错误"),
    USER_DISABLED(2003, "账号已被禁用，请联系平台客服"),
    USERNAME_EXISTS(2004, "该账号已注册"),
    PHONE_EXISTS(2005, "该手机号已注册"),
    SMS_CODE_ERROR(2006, "验证码不正确"),
    SMS_CODE_EXPIRED(2007, "验证码已失效，请重新获取"),
    SMS_SEND_TOO_FREQUENT(2008, "验证码发送过于频繁，请稍后再试"),
    PASSWORD_CONFIRM_ERROR(2009, "两次输入的密码不一致"),
    OLD_PASSWORD_ERROR(2010, "原密码不正确"),

    /* ---------- 老师 ---------- */
    TEACHER_NOT_FOUND(3001, "老师不存在"),
    TEACHER_NOT_AUDITED(3002, "老师资质尚未通过审核"),
    TEACHER_NOT_VERIFIED(3003, "请先完成老师入驻认证"),
    TEACHER_OFFLINE(3004, "该老师已下架"),
    CERT_REQUIRED(3005, "请至少上传一张认证材料"),
    TEACHER_PROFILE_INCOMPLETE(3006, "请先完善入驻资料"),
    SUBJECT_REQUIRED(3007, "请至少设置一个可教科目与价格"),
    CERT_NOT_FOUND(3008, "认证材料不存在"),
    AUDIT_REMARK_REQUIRED(3009, "驳回时必须填写原因"),
    TEACHER_AUDIT_DONE(3010, "该老师已通过审核，无需重复审核"),

    /* ---------- 课程与时段 ---------- */
    COURSE_NOT_FOUND(4001, "课程不存在"),
    COURSE_OFFLINE(4002, "课程已下架"),
    SCHEDULE_NOT_FOUND(4003, "时段不存在"),
    SCHEDULE_NOT_AVAILABLE(4004, "该时段已被预约，请重新选择"),
    SCHEDULE_TIME_CONFLICT(4005, "该时间段与已有排课重叠"),
    SCHEDULE_EXPIRED(4006, "该时段已过上课时间"),
    SCHEDULE_OWNER_ERROR(4007, "只能操作自己的排课时段"),

    /* ---------- 订单 ---------- */
    ORDER_NOT_FOUND(5001, "订单不存在"),
    ORDER_STATUS_ILLEGAL(5002, "当前订单状态不允许该操作"),
    ORDER_EXPIRED(5003, "订单已超时关闭，请重新下单"),
    ORDER_NOT_OWNER(5004, "只能操作自己的订单"),
    ORDER_ALREADY_REVIEWED(5005, "该订单已评价"),
    ORDER_DUPLICATE(5006, "同一时段已存在有效订单"),

    /* ---------- 支付与退款 ---------- */
    PAY_RECORD_NOT_FOUND(6001, "支付流水不存在"),
    PAY_STATUS_ERROR(6002, "支付状态不正确"),
    PAY_AMOUNT_MISMATCH(6003, "支付金额与订单金额不一致"),
    REFUND_NOT_FOUND(6004, "退款单不存在"),
    REFUND_STATUS_ERROR(6005, "退款单状态不正确"),
    REFUND_EXISTS(6006, "该订单已有处理中的退款申请"),

    /* ---------- 文件 ---------- */
    FILE_EMPTY(7001, "上传文件不能为空"),
    FILE_TYPE_NOT_ALLOWED(7002, "不支持的文件类型"),
    FILE_TOO_LARGE(7003, "文件大小超出限制"),
    FILE_UPLOAD_FAILED(7004, "文件上传失败");


    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}

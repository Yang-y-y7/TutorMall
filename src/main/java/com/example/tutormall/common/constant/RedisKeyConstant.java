package com.example.tutormall.common.constant;

/**
 * Redis key 统一收口，禁止在业务代码里散落字符串。
 * 命名规范：tm:{模块}:{业务}:{标识}
 */
public final class RedisKeyConstant {

    private RedisKeyConstant() {
    }

    private static final String PREFIX = "tm:";

    /* ---------- 字典缓存 ---------- */
    public static final String DICT_SUBJECT = PREFIX + "dict:subject";
    public static final String DICT_GRADE = PREFIX + "dict:grade";

    /* ---------- 登录态 ---------- */
    /** 登录用户对象缓存：tm:auth:login:{userId} */
    public static final String LOGIN_USER = PREFIX + "auth:login:%d";
    /** 有效 token 白名单：tm:auth:token:{userId}:{jti} */
    public static final String TOKEN_VALID = PREFIX + "auth:token:%d:%s";
    /** token 黑名单（登出/封禁）：tm:auth:blacklist:{jti} */
    public static final String TOKEN_BLACKLIST = PREFIX + "auth:blacklist:%s";

    /* ---------- 验证码 ---------- */
    /** 短信验证码：tm:captcha:sms:{scene}:{phone} */
    public static final String SMS_CODE = PREFIX + "captcha:sms:%s:%s";
    /** 短信发送频控：tm:captcha:limit:{phone} */
    public static final String SMS_SEND_LIMIT = PREFIX + "captcha:limit:%s";

    /* ---------- 老师与时段 ---------- */
    /** 老师详情缓存：tm:teacher:detail:{teacherId} */
    public static final String TEACHER_DETAIL = PREFIX + "teacher:detail:%d";
    /** 时段状态缓存：tm:schedule:stock:{teacherId}:{yyyyMMdd} */
    public static final String SCHEDULE_STOCK = PREFIX + "schedule:stock:%d:%s";
    /** 热门老师周榜：tm:rank:teacher:week:{yyyyWW} */
    public static final String RANK_TEACHER_WEEK = PREFIX + "rank:teacher:week:%s";

    /* ---------- 分布式锁 ---------- */
    public static final String LOCK_SCHEDULE = PREFIX + "lock:schedule:%d";
    public static final String LOCK_ORDER_CREATE = PREFIX + "lock:order:create:%d";
    public static final String LOCK_REFUND_AUDIT = PREFIX + "lock:refund:audit:%d";

    /* ---------- 订单与幂等 ---------- */
    /** 下单幂等 token：tm:idem:order:{token} */
    public static final String IDEMPOTENT_ORDER = PREFIX + "idem:order:%s";
    /** 订单超时关闭延迟队列（ZSet） */
    public static final String DELAY_ORDER_CLOSE = PREFIX + "delay:order:close";

    /* ---------- 统计 ---------- */
    /** 未读消息数：tm:msg:unread:{userId} */
    public static final String MSG_UNREAD = PREFIX + "msg:unread:%d";
    /** 看板日活（HyperLogLog）：tm:stat:uv:{yyyyMMdd} */
    public static final String STAT_UV = PREFIX + "stat:uv:%s";

    /* ---------- 限流 ---------- */
    /** tm:rate:{api}:{userId}:{yyyyMMddHHmm} */
    public static final String RATE_LIMIT = PREFIX + "rate:%s:%s:%s";

    public static String loginUser(Long userId) {
        return String.format(LOGIN_USER, userId);
    }

    public static String tokenValid(Long userId, String jti) {
        return String.format(TOKEN_VALID, userId, jti);
    }

    public static String tokenBlacklist(String jti) {
        return String.format(TOKEN_BLACKLIST, jti);
    }

    public static String smsCode(String scene, String phone) {
        return String.format(SMS_CODE, scene, phone);
    }

    public static String smsSendLimit(String phone) {
        return String.format(SMS_SEND_LIMIT, phone);
    }
}

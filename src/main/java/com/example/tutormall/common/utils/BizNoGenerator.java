package com.example.tutormall.common.utils;

import cn.hutool.core.util.RandomUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 业务单号生成：前缀 + 秒级时间 + 6 位随机数
 */
public final class BizNoGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private BizNoGenerator() {
    }

    public static String generate(String prefix) {
        return prefix + LocalDateTime.now().format(FORMATTER) + RandomUtil.randomNumbers(6);
    }
}

package com.hospital.registration.util;

import com.hospital.registration.exception.BusinessException;
import org.springframework.util.StringUtils;

/**
 * 手机号格式工具类。
 * 前端为了便于阅读会显示空格分组，后端入库和查询前统一归一化为 11 位数字。
 */
public final class PhoneNumbers {

    private PhoneNumbers() {
    }

    /**
     * 必填手机号标准化：去掉空格并校验为 1 开头的 11 位数字。
     */
    public static String normalizeRequired(String value) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessException("请输入手机号");
        }
        return normalize(value);
    }

    public static String normalizeOptional(String value) {
        // 医生手机号等字段允许为空；有值时仍然执行完整格式校验。
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return normalize(value);
    }

    /**
     * 搜索框允许输入带空格的手机号，查询前统一去空格，提高匹配成功率。
     */
    public static String normalizeSearchText(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        String trimmed = value.trim();
        if (trimmed.matches("[0-9\\s]+")) {
            return trimmed.replaceAll("\\s+", "");
        }
        return trimmed;
    }

    private static String normalize(String value) {
        // 允许用户复制带空格的号码，但不允许出现横线、字母等其他字符。
        String trimmed = value.trim();
        if (!trimmed.matches("[0-9\\s]+")) {
            throw new BusinessException("手机号只能包含数字和空格");
        }
        String digits = trimmed.replaceAll("\\s+", "");
        if (!digits.matches("1\\d{10}")) {
            throw new BusinessException("手机号必须为1开头的11位数字");
        }
        return digits;
    }
}

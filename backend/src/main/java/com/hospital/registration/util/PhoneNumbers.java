package com.hospital.registration.util;

import com.hospital.registration.exception.BusinessException;
import org.springframework.util.StringUtils;

public final class PhoneNumbers {

    private PhoneNumbers() {
    }

    public static String normalizeRequired(String value) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessException("请输入手机号");
        }
        return normalize(value);
    }

    public static String normalizeOptional(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return normalize(value);
    }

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

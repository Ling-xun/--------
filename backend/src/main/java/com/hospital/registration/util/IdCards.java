package com.hospital.registration.util;

import com.hospital.registration.exception.BusinessException;
import org.springframework.util.StringUtils;

/**
 * 身份证号格式工具类。
 * 统一处理空格、大小写和基本长度格式，避免各个业务入口各自校验导致规则不一致。
 */
public final class IdCards {

    private IdCards() {
    }

    public static String normalizeOptional(String value) {
        // 身份证号不是所有预约都必填；为空时返回 null，方便数据库唯一索引处理。
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String trimmed = value.trim();
        if (!trimmed.matches("[0-9Xx\\s]+")) {
            throw new BusinessException("身份证号只能包含数字、空格和末位X");
        }
        String normalized = trimmed.replaceAll("\\s+", "").toUpperCase();
        if (!normalized.matches("\\d{17}[0-9X]")) {
            throw new BusinessException("身份证号必须为18位，格式为xxxxxx xxxx xxxx xxxx");
        }
        // 数据库存储不带空格的标准格式，前端展示时再按分组格式化。
        return normalized;
    }
}

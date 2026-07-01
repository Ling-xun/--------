package com.hospital.registration.exception;

/**
 * 业务异常。
 * 用于表达号源不足、重复预约、登录失败等可预期的业务错误。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}

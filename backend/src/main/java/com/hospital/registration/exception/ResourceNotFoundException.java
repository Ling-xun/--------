package com.hospital.registration.exception;

/**
 * 资源不存在异常。
 * 当根据 id、预约号或手机号查询不到数据时抛出，并统一返回 404。
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

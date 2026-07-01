package com.hospital.registration.dto;

import java.util.List;
import org.springframework.data.domain.Page;

/**
 * 统一分页响应结构。
 * 将 Spring Data 的 Page 转成前端更容易使用的 records/total/page/size 格式。
 */
public record PageResponse<T>(
        List<T> records,
        long total,
        int page,
        int size,
        int totalPages
) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getTotalElements(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages()
        );
    }
}

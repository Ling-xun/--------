package com.hospital.registration.service;

import com.hospital.registration.entity.OperationLog;
import com.hospital.registration.repository.OperationLogRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 操作日志服务。
 * 记录关键后台操作，并支持按角色、动作和日期范围分页查询。
 */
@Service
@RequiredArgsConstructor
public class OperationLogService {

    private final OperationLogRepository operationLogRepository;

    @Transactional
    public void record(String actorRole, String actorName, String action, String targetType, Long targetId, String detail) {
        // 控制器传入操作者和目标对象，服务层统一落库。
        OperationLog log = new OperationLog();
        log.setActorRole(actorRole);
        log.setActorName(actorName);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetail(detail);
        operationLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public Page<OperationLog> findAll(String actorRole, String action, LocalDate from, LocalDate to, Pageable pageable) {
        // Specification 让日志查询条件可以按需组合，便于后台筛选。
        Specification<OperationLog> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(actorRole)) {
                predicates.add(criteriaBuilder.equal(root.get("actorRole"), actorRole.trim()));
            }
            if (StringUtils.hasText(action)) {
                predicates.add(criteriaBuilder.like(root.get("action"), "%" + action.trim() + "%"));
            }
            if (from != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), from.atStartOfDay()));
            }
            if (to != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), to.atTime(LocalTime.MAX)));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
        return operationLogRepository.findAll(spec, pageable);
    }
}

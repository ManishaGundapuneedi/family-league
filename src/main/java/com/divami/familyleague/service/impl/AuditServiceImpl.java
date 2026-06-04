package com.divami.familyleague.service.impl;

import com.divami.familyleague.common.util.SecurityUtils;
import com.divami.familyleague.entity.AuditLog;
import com.divami.familyleague.entity.User;
import com.divami.familyleague.repository.AuditLogRepository;
import com.divami.familyleague.service.interfaces.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String entityName, Long entityId, String action,
                    Map<String, Object> oldValues, Map<String, Object> newValues) {
        try {
            AuditLog entry = new AuditLog();
            entry.setEntityName(entityName);
            entry.setEntityId(entityId);
            entry.setAction(action);
            entry.setOldValues(oldValues);
            entry.setNewValues(newValues);

            try {
                User user = securityUtils.currentUser();
                entry.setChangedBy(user);
            } catch (Exception e) {
                // System-triggered change — no authenticated user
            }

            auditLogRepository.save(entry);
        } catch (Exception e) {
            // Audit logging must never break the main flow
            log.error("Failed to write audit log: entity={}, id={}, action={}", entityName, entityId, action, e);
        }
    }
}

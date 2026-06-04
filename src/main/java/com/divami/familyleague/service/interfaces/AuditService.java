package com.divami.familyleague.service.interfaces;

import java.util.Map;

public interface AuditService {
    void log(String entityName, Long entityId, String action,
             Map<String, Object> oldValues, Map<String, Object> newValues);
}

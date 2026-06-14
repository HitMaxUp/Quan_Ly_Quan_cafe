package com.brewmaster.server.service;

import com.brewmaster.server.dao.AuditDAO;
import com.brewmaster.server.dao.DataAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuditService {
    public static final String RESULT_SUCCESS = "SUCCESS";
    public static final String RESULT_FAILURE = "FAILURE";

    private static final Logger LOGGER = LoggerFactory.getLogger(AuditService.class);

    private final AuditDAO auditDAO;

    public AuditService(AuditDAO auditDAO) {
        this.auditDAO = auditDAO;
    }

    public void record(Long userId, String action, String entityType, Long entityId, String result, String details) {
        try {
            auditDAO.record(userId, action, entityType, entityId, result, details);
        } catch (DataAccessException exception) {
            LOGGER.warn("Unable to persist audit log action={} entityType={} entityId={}",
                    action, entityType, entityId, exception);
        }
    }
}

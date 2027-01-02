
package com.bernardomg.security.adapter.inbound.jpa.model.audit;

import com.bernardomg.framework.audit.domain.model.AuditDetails;
import com.bernardomg.framework.audit.domain.model.AuditDetails.AuditUser;
import com.bernardomg.framework.audit.jpa.model.AuditMetadataMapper;

public final class SecurityAuditMetadataMapper {

    public static final AuditDetails toDomain(final SecurityAuditMetadata audit) {
        final AuditDetails details;

        if (audit == null) {
            details = new AuditDetails();
        } else {
            details = AuditMetadataMapper.toDomain(audit, toAuditUser(audit.getCreatedBy()),
                toAuditUser(audit.getUpdatedBy()));
        }

        return details;
    }

    private static final AuditUser toAuditUser(final AuditUserEntity user) {
        final AuditUser details;

        if (user == null) {
            details = null;
        } else {
            details = new AuditUser(user.getEmail(), user.getUsername(), user.getName());
        }

        return details;
    }

    private SecurityAuditMetadataMapper() {
        super();
    }

}


package com.bernardomg.security.adapter.inbound.jpa.repository.audit;

import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditUserEntity;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.security.domain.audit.model.AuditDetails.AuditUser;

public final class AuditMetadataMapper {

    public static final AuditDetails toDomain(final AuditMetadata audit) {
        final AuditDetails details;

        if (audit == null) {
            details = new AuditDetails();
        } else {
            details = new AuditDetails(audit.getCreatedAt(), toAuditUser(audit.getCreatedBy()), audit.getUpdatedAt(),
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

    private AuditMetadataMapper() {
        super();
    }

}

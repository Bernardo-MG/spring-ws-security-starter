
package com.bernardomg.security.adapter.outbound.rest.audit.model;

import com.bernardomg.framework.audit.domain.model.AuditDetails;
import com.bernardomg.framework.audit.domain.model.AuditDetails.AuditUser;
import com.bernardomg.security.adapter.outbound.rest.user.dto.AuditDetailsDto;
import com.bernardomg.security.adapter.outbound.rest.user.dto.AuditUserDto;

public final class AuditDtoMapper {

    public static final AuditDetailsDto toDto(final AuditDetails audit) {
        final AuditDetailsDto dto;

        if (audit == null) {
            dto = null;
        } else {
            dto = new AuditDetailsDto().createdAt(audit.createdAt())
                .createdBy(toAuditUser(audit.createdBy()))
                .updatedAt(audit.updatedAt())
                .updatedBy(toAuditUser(audit.updatedBy()));
        }

        return dto;
    }

    private static final AuditUserDto toAuditUser(final AuditUser user) {
        final AuditUserDto dto;

        if (user == null) {
            dto = null;
        } else {
            dto = new AuditUserDto().email(user.email())
                .username(user.username())
                .name(user.name());
        }

        return dto;
    }

    private AuditDtoMapper() {
        super();
    }

}

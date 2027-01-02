
package com.bernardomg.security.adapter.inbound.jpa.repository.role;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import com.bernardomg.framework.audit.domain.model.AuditDetails;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.SecurityAuditMetadataMapper;
import com.bernardomg.security.adapter.inbound.jpa.model.permission.ResourcePermissionEntity;
import com.bernardomg.security.adapter.inbound.jpa.model.role.RoleEntity;
import com.bernardomg.security.adapter.inbound.jpa.repository.permission.ResourcePermissionEntityMapper;
import com.bernardomg.security.domain.permission.comparator.ResourcePermissionComparator;
import com.bernardomg.security.domain.permission.model.ResourcePermission;
import com.bernardomg.security.domain.role.filter.RoleFilter;
import com.bernardomg.security.domain.role.model.Role;

/**
 * Role repository mapper.
 */
public final class RoleEntityMapper {

    public static final Role toDomain(final RoleEntity role) {
        final Collection<ResourcePermission> permissions;
        final AuditDetails                   audit;

        if (role.getPermissions() == null) {
            permissions = List.of();
        } else {
            permissions = role.getPermissions()
                .stream()
                .filter(Objects::nonNull)
                .map(ResourcePermissionEntityMapper::toDomain)
                // TODO: should sort in the query
                .sorted(new ResourcePermissionComparator())
                .toList();
        }

        audit = SecurityAuditMetadataMapper.toDomain(role.getAudit());

        return new Role(role.getName(), permissions, audit);
    }

    public static final void toEntity(final RoleEntity entity, final Role role,
            final Collection<ResourcePermissionEntity> permissions) {
        entity.setName(role.name());
        if (entity.getPermissions() == null) {
            entity.setPermissions(new ArrayList<>(permissions));
        } else if (!new ArrayList<>(entity.getPermissions()).equals(new ArrayList<>(permissions))) {
            entity.getPermissions()
                .clear();
            entity.getPermissions()
                .addAll(permissions);
        }
    }

    public static final RoleEntity toEntity(final RoleFilter role) {
        final RoleEntity entity;

        // TODO: does it make sense filtering by name?
        entity = new RoleEntity();
        entity.setName(role.name()
            .orElse(null));

        return entity;
    }

    private RoleEntityMapper() {
        super();
    }

}

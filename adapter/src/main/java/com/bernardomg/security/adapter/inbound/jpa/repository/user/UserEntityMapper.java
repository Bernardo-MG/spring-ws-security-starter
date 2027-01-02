
package com.bernardomg.security.adapter.inbound.jpa.repository.user;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

import com.bernardomg.framework.audit.domain.model.AuditDetails;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.SecurityAuditMetadataMapper;
import com.bernardomg.security.adapter.inbound.jpa.model.role.RoleEntity;
import com.bernardomg.security.adapter.inbound.jpa.model.user.UserEntity;
import com.bernardomg.security.adapter.inbound.jpa.repository.permission.ResourcePermissionEntityMapper;
import com.bernardomg.security.adapter.inbound.jpa.repository.role.RoleEntityMapper;
import com.bernardomg.security.domain.permission.model.ResourcePermission;
import com.bernardomg.security.domain.role.comparator.RoleComparator;
import com.bernardomg.security.domain.role.model.Role;
import com.bernardomg.security.domain.user.filter.UserFilter;
import com.bernardomg.security.domain.user.model.User;

/**
 * User repository mapper.
 */
public final class UserEntityMapper {

    public static final User toDomain(final UserEntity user) {
        final Collection<Role>               roles;
        final Collection<ResourcePermission> permissions;
        final AuditDetails                   audit;

        roles = user.getRoles()
            .stream()
            .filter(Objects::nonNull)
            .map(RoleEntityMapper::toDomain)
            .sorted(new RoleComparator())
            .collect(Collectors.toCollection(ArrayList::new));
        permissions = user.getRoles()
            .stream()
            .filter(Objects::nonNull)
            .map(RoleEntity::getPermissions)
            .filter(Objects::nonNull)
            .flatMap(Collection::stream)
            .filter(Objects::nonNull)
            .map(ResourcePermissionEntityMapper::toDomain)
            .distinct()
            .collect(Collectors.toCollection(ArrayList::new));

        audit = SecurityAuditMetadataMapper.toDomain(user.getAudit());

        return new User(user.getEmail(), user.getUsername(), user.getName(), user.getEnabled(), user.getNotExpired(),
            user.getNotLocked(), user.getPasswordNotExpired(), roles, permissions, audit);
    }

    public static final void toEntity(final UserEntity entity, final User user, final Collection<RoleEntity> roles) {
        entity.setUsername(user.username());
        entity.setName(user.name());
        entity.setEmail(user.email());
        entity.setEnabled(user.enabled());
        entity.setNotExpired(user.notExpired());
        entity.setNotLocked(user.notLocked());
        entity.setPasswordNotExpired(user.passwordNotExpired());
        if (entity.getRoles() == null) {
            entity.setRoles(new ArrayList<>(roles));
        } else if (!new ArrayList<>(entity.getRoles()).equals(new ArrayList<>(roles))) {
            entity.getRoles()
                .clear();
            entity.getRoles()
                .addAll(roles);
        }
    }

    public static final UserEntity toEntity(final UserFilter user) {
        final UserEntity entity;

        entity = new UserEntity();
        entity.setUsername(user.username());
        entity.setName(user.name());
        entity.setEmail(user.email());
        entity.setEnabled(user.enabled());
        entity.setNotExpired(user.notExpired());
        entity.setNotLocked(user.notLocked());
        entity.setPasswordNotExpired(user.passwordNotExpired());

        return entity;
    }

    private UserEntityMapper() {
        super();
    }

}

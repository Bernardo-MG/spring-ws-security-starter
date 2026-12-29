/**
 * The MIT License (MIT)
 * <p>
 * Copyright (c) 2023-2025 the original author or authors.
 * <p>
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * <p>
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * <p>
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.bernardomg.security.adapter.inbound.jpa.repository.role;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Pageable;

import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.pagination.springframework.SpringPagination;
import com.bernardomg.security.adapter.inbound.jpa.model.permission.ResourcePermissionEntity;
import com.bernardomg.security.adapter.inbound.jpa.model.role.RoleEntity;
import com.bernardomg.security.adapter.inbound.jpa.repository.permission.ResourcePermissionEntityMapper;
import com.bernardomg.security.adapter.inbound.jpa.repository.permission.ResourcePermissionSpringRepository;
import com.bernardomg.security.domain.permission.exception.MissingResourcePermissionException;
import com.bernardomg.security.domain.permission.model.ResourcePermission;
import com.bernardomg.security.domain.role.filter.RoleFilter;
import com.bernardomg.security.domain.role.model.Role;
import com.bernardomg.security.domain.role.repository.RoleRepository;

/**
 * Role repository based on JPA entities.
 *
 * @author Bernardo Mart&iacute;nez Garrido
 */
public final class JpaRoleRepository implements RoleRepository {

    /**
     * Logger for the class.
     */
    private static final Logger                      log = LoggerFactory.getLogger(JpaRoleRepository.class);

    /**
     * Resource permission repository.
     */
    private final ResourcePermissionSpringRepository resourcePermissionSpringRepository;

    /**
     * Role repository.
     */
    private final RoleSpringRepository               roleSpringRepository;

    /**
     * User roles repository.
     */
    private final UserRoleSpringRepository           userRoleSpringRepository;

    public JpaRoleRepository(final RoleSpringRepository roleSpringRepo,
            final ResourcePermissionSpringRepository resourcePermissionSpringRepo,
            final UserRoleSpringRepository userRoleSpringRepo) {
        super();

        roleSpringRepository = Objects.requireNonNull(roleSpringRepo);
        resourcePermissionSpringRepository = Objects.requireNonNull(resourcePermissionSpringRepo);
        userRoleSpringRepository = Objects.requireNonNull(userRoleSpringRepo);
    }

    @Override
    public final void delete(final String name) {
        log.trace("Deleting role {}", name);

        roleSpringRepository.deleteByName(name);

        log.trace("Deleted role {}", name);
    }

    @Override
    public final boolean exists(final String name) {
        final boolean existing;

        log.trace("Checking role {} exists", name);

        existing = roleSpringRepository.existsByNameIgnoreCase(name);

        log.trace("Checked role {} exists: {}", name, existing);

        return existing;
    }

    @Override
    public final Page<Role> findAll(final RoleFilter query, final Pagination pagination, final Sorting sorting) {
        final RoleEntity                                 sample;
        final Pageable                                   pageable;
        final org.springframework.data.domain.Page<Role> page;
        final Page<Role>                                 read;

        log.debug("Finding all roles for query {} with pagination {} and sorting {}", query, pagination, sorting);

        sample = RoleEntityMapper.toEntity(query);

        pageable = SpringPagination.toPageable(pagination, sorting);
        page = roleSpringRepository.findAll(Example.of(sample), pageable)
            .map(RoleEntityMapper::toDomain);

        read = SpringPagination.toPage(page);

        log.debug("Found all roles for query {} with pagination {} and sorting {}: {}", query, pagination, sorting,
            read);

        return read;
    }

    @Override
    public final Optional<Role> findOne(final String name) {
        final Optional<Role> read;

        log.trace("Finding role {}", name);

        read = roleSpringRepository.findByName(name)
            .map(RoleEntityMapper::toDomain);

        log.trace("Found role {}", read);

        return read;
    }

    @Override
    public final boolean isLinkedToUser(final String name) {
        final boolean exists;

        log.trace("Checking if role {} is linked to user", name);

        // TODO: rename, it is not clear what this method is for
        // TODO: the roles shouldn't know about users

        exists = roleSpringRepository.findByName(name)
            .map(role -> userRoleSpringRepository.existsByRoleId(role.getId()))
            .orElse(false);

        log.trace("Checked if role {} is linked to user: {}", name, exists);

        return exists;
    }

    @Override
    public final Role save(final Role role) {
        final Optional<RoleEntity> existing;
        final RoleEntity           entity;
        final RoleEntity           saved;
        final Role                 created;

        log.trace("Saving role {}", role);

        existing = roleSpringRepository.findByName(role.name());
        entity = existing.orElseGet(RoleEntity::new);
        updateEntity(entity, role);

        saved = roleSpringRepository.save(entity);

        created = RoleEntityMapper.toDomain(saved);

        log.trace("Saved role {}", created);

        return created;
    }

    private final Collection<ResourcePermissionEntity>
            loadPermissions(final Collection<ResourcePermission> permissions) {
        final Collection<String>                                resources;
        final Collection<String>                                actions;
        final Map<ResourcePermission, ResourcePermissionEntity> existing;

        resources = permissions.stream()
            .map(ResourcePermission::resource)
            .distinct()
            .toList();
        actions = permissions.stream()
            .map(ResourcePermission::action)
            .distinct()
            .toList();

        existing = resourcePermissionSpringRepository.findByResourceInAndActionIn(resources, actions)
            .stream()
            .collect(Collectors.toMap(ResourcePermissionEntityMapper::toDomain, entity -> entity));

        return permissions.stream()
            .distinct()
            .map(permission -> Optional.ofNullable(existing.get(permission))
                .orElseThrow(() -> {
                    final String permissionName = permission.resource() + ":" + permission.action();

                    log.error("Missing permission {}", permissionName);
                    return new MissingResourcePermissionException(permissionName);
                }))
            .toList();
    }

    private final void updateEntity(final RoleEntity entity, final Role role) {
        final Collection<ResourcePermissionEntity> permissions;

        if (role.permissions()
            .isEmpty()) {
            permissions = List.of();
        } else {
            permissions = loadPermissions(role.permissions());
        }

        RoleEntityMapper.toEntity(entity, role, permissions);
    }

}

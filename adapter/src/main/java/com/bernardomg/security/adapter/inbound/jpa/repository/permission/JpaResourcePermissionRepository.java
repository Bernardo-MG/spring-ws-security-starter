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

package com.bernardomg.security.adapter.inbound.jpa.repository.permission;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;

import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.pagination.springframework.SpringPagination;
import com.bernardomg.security.adapter.inbound.jpa.model.permission.ActionEntity;
import com.bernardomg.security.adapter.inbound.jpa.model.permission.ResourceEntity;
import com.bernardomg.security.adapter.inbound.jpa.model.permission.ResourcePermissionEntity;
import com.bernardomg.security.domain.permission.exception.MissingActionException;
import com.bernardomg.security.domain.permission.exception.MissingResourceException;
import com.bernardomg.security.domain.permission.model.ResourcePermission;
import com.bernardomg.security.domain.permission.repository.ResourcePermissionRepository;

/**
 * Resource permissions repository based on JPA entities.
 *
 * @author Bernardo Mart&iacute;nez Garrido
 */
public final class JpaResourcePermissionRepository implements ResourcePermissionRepository {

    /**
     * Logger for the class.
     */
    private static final Logger                      log = LoggerFactory
        .getLogger(JpaResourcePermissionRepository.class);

    private final ActionSpringRepository             actionSpringRepository;

    /**
     * Resource permissions repository.
     */
    private final ResourcePermissionSpringRepository resourcePermissionSpringRepository;

    private final ResourceSpringRepository           resourceSpringRepository;

    public JpaResourcePermissionRepository(final ResourcePermissionSpringRepository resourcePermissionSpringRepo,
            final ActionSpringRepository actionSpringRepo, final ResourceSpringRepository resourceSpringRepo) {
        super();

        resourcePermissionSpringRepository = Objects.requireNonNull(resourcePermissionSpringRepo);
        actionSpringRepository = Objects.requireNonNull(actionSpringRepo);
        resourceSpringRepository = Objects.requireNonNull(resourceSpringRepo);
    }

    @Override
    public final boolean exists(final String resource, final String action) {
        final boolean exists;

        log.debug("Checking if resource permission {}:{} exists", resource, action);

        exists = resourcePermissionSpringRepository.existsByResourceAndAction(resource, action);

        log.debug("Checked if resource permission {}:{} exists: {}", resource, action, exists);

        return exists;
    }

    @Override
    public final Collection<ResourcePermission> findAll() {
        final Collection<ResourcePermission> read;

        log.debug("Finding all resource permissions");

        read = resourcePermissionSpringRepository.findAll()
            .stream()
            .map(ResourcePermissionEntityMapper::toDomain)
            .toList();

        log.debug("Found all resource permissions: {}", read);

        return read;
    }

    @Override
    public final Page<ResourcePermission> findAll(final Pagination pagination, final Sorting sorting) {
        final Pageable                                                 pageable;
        final org.springframework.data.domain.Page<ResourcePermission> page;
        final Page<ResourcePermission>                                 read;

        log.debug("Finding all permissions for pagination {} and sorting {}", pagination, sorting);

        pageable = SpringPagination.toPageable(pagination, sorting);
        page = resourcePermissionSpringRepository.findAll(pageable)
            .map(ResourcePermissionEntityMapper::toDomain);

        read = SpringPagination.toPage(page);

        log.debug("Found all permissions for pagination {} and sorting {}: read", pagination, sorting, read);

        return read;
    }

    @Override
    public final Collection<ResourcePermission> saveAll(final Collection<ResourcePermission> permissions) {
        final Collection<String>                                resources;
        final Collection<String>                                actions;
        final Map<ResourcePermission, ResourcePermissionEntity> existing;
        final List<ResourcePermissionEntity>                    entities;
        final List<ResourcePermissionEntity>                    created;
        final Collection<ResourcePermission>                    saved;

        log.debug("Saving resource permissions {}", permissions);

        resources = permissions.stream()
            .map(ResourcePermission::resource)
            .distinct()
            .toList();
        actions = permissions.stream()
            .map(ResourcePermission::action)
            .distinct()
            .toList();
        validateResources(resources);
        validateActions(actions);

        existing = resourcePermissionSpringRepository.findByResourceInAndActionIn(resources, actions)
            .stream()
            .collect(Collectors.toMap(ResourcePermissionEntityMapper::toDomain, entity -> entity));

        entities = permissions.stream()
            .distinct()
            .map(permission -> Optional.ofNullable(existing.get(permission))
                .orElseGet(() -> ResourcePermissionEntityMapper.toEntity(permission)))
            .toList();

        created = resourcePermissionSpringRepository.saveAll(entities);

        saved = created.stream()
            .map(ResourcePermissionEntityMapper::toDomain)
            .toList();

        log.debug("Saved resource permissions {}", saved);

        return saved;
    }

    private final void validateActions(final Collection<String> actions) {
        final Set<String> existing;

        existing = actionSpringRepository.findByNameIn(actions)
            .stream()
            .map(ActionEntity::getName)
            .collect(Collectors.toSet());

        actions.stream()
            .filter(action -> !existing.contains(action))
            .findFirst()
            .ifPresent(action -> {
                log.error("Missing action {}", action);
                throw new MissingActionException(action);
            });
    }

    private final void validateResources(final Collection<String> resources) {
        final Set<String> existing;

        existing = resourceSpringRepository.findByNameIn(resources)
            .stream()
            .map(ResourceEntity::getName)
            .collect(Collectors.toSet());

        resources.stream()
            .filter(resource -> !existing.contains(resource))
            .findFirst()
            .ifPresent(resource -> {
                log.error("Missing resource {}", resource);
                throw new MissingResourceException(resource);
            });
    }

}

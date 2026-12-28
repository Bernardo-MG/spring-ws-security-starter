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
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bernardomg.security.adapter.inbound.jpa.model.permission.ResourceEntity;
import com.bernardomg.security.domain.permission.model.Resource;
import com.bernardomg.security.domain.permission.repository.ResourceRepository;

/**
 * Resource repository based on JPA entities.
 *
 * @author Bernardo Mart&iacute;nez Garrido
 */
public final class JpaResourceRepository implements ResourceRepository {

    /**
     * Logger for the class.
     */
    private static final Logger            log = LoggerFactory.getLogger(JpaResourceRepository.class);

    /**
     * Resource repository.
     */
    private final ResourceSpringRepository resourceSpringRepository;

    public JpaResourceRepository(final ResourceSpringRepository resourceSpringRepo) {
        super();

        resourceSpringRepository = Objects.requireNonNull(resourceSpringRepo);
    }

    @Override
    public final Collection<String> findAllNames() {
        final Collection<String> names;

        log.debug("Finding all resource names");

        names = resourceSpringRepository.findAllNames();

        log.debug("Found all resource names: {}", names);

        return names;
    }

    @Override
    public final Collection<Resource> saveAll(final Collection<Resource> resources) {
        final Collection<String>          names;
        final Map<String, ResourceEntity> existing;
        final List<ResourceEntity>        entities;
        final List<Resource>              created;

        log.debug("Saving resources {}", resources);

        names = resources.stream()
            .map(Resource::name)
            .distinct()
            .toList();
        existing = resourceSpringRepository.findByNameIn(names)
            .stream()
            .collect(Collectors.toMap(ResourceEntity::getName, entity -> entity));

        entities = resources.stream()
            .distinct()
            .map(value -> Optional.ofNullable(existing.get(value.name()))
                .orElseGet(() -> ResourceEntityMapper.toEntity(value)))
            .toList();

        created = resourceSpringRepository.saveAll(entities)
            .stream()
            .map(ResourceEntityMapper::toDomain)
            .toList();

        log.debug("Saved resources {}", created);

        return created;
    }

}

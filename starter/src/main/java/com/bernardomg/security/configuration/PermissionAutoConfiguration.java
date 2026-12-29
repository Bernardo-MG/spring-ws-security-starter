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

package com.bernardomg.security.configuration;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.bernardomg.security.adapter.inbound.jpa.repository.permission.ActionSpringRepository;
import com.bernardomg.security.adapter.inbound.jpa.repository.permission.JpaActionRepository;
import com.bernardomg.security.adapter.inbound.jpa.repository.permission.JpaResourcePermissionRepository;
import com.bernardomg.security.adapter.inbound.jpa.repository.permission.JpaResourceRepository;
import com.bernardomg.security.adapter.inbound.jpa.repository.permission.ResourcePermissionSpringRepository;
import com.bernardomg.security.adapter.inbound.jpa.repository.permission.ResourceSpringRepository;
import com.bernardomg.security.adapter.inbound.jpa.repository.role.JpaRoleRepository;
import com.bernardomg.security.adapter.inbound.jpa.repository.role.RoleSpringRepository;
import com.bernardomg.security.adapter.inbound.jpa.repository.role.UserRoleSpringRepository;
import com.bernardomg.security.domain.permission.repository.ActionRepository;
import com.bernardomg.security.domain.permission.repository.ResourcePermissionRepository;
import com.bernardomg.security.domain.permission.repository.ResourceRepository;
import com.bernardomg.security.domain.role.repository.RoleRepository;
import com.bernardomg.security.usecase.permission.service.DefaultPermissionService;
import com.bernardomg.security.usecase.permission.service.PermissionService;
import com.bernardomg.security.usecase.role.service.DefaultRoleService;
import com.bernardomg.security.usecase.role.service.RoleService;

/**
 * Security configuration.
 *
 * @author Bernardo Mart&iacute;nez Garrido
 *
 */
@AutoConfiguration(after = JpaSecurityAutoConfiguration.class)
@Configuration(proxyBeanMethods = false)
public class PermissionAutoConfiguration {

    public PermissionAutoConfiguration() {
        super();
    }

    @Bean("actionRepository")
    public ActionRepository getActionRepository(final ActionSpringRepository actionRepository) {
        return new JpaActionRepository(actionRepository);
    }

    @Bean("permissionService")
    public PermissionService getPermissionService(final ResourcePermissionRepository resourcePermissionRepository) {
        return new DefaultPermissionService(resourcePermissionRepository);
    }

    @Bean("resourcePermissionRepository")
    public ResourcePermissionRepository getResourcePermissionRepository(
            final ResourcePermissionSpringRepository resourcePermissionRepository,
            final ActionSpringRepository actionRepository, final ResourceSpringRepository resourceRepository) {
        return new JpaResourcePermissionRepository(resourcePermissionRepository, actionRepository, resourceRepository);
    }

    @Bean("resourceRepository")
    public ResourceRepository getResourceRepository(final ResourceSpringRepository resourceRepository) {
        return new JpaResourceRepository(resourceRepository);
    }

    @Bean("roleRepository")
    public RoleRepository getRoleRepository(final RoleSpringRepository roleSpringRepository,
            final ResourcePermissionSpringRepository resourcePermissionSpringRepository,
            final UserRoleSpringRepository userRoleSpringRepository) {
        return new JpaRoleRepository(roleSpringRepository, resourcePermissionSpringRepository,
            userRoleSpringRepository);
    }

    @Bean("roleService")
    public RoleService getRoleService(final RoleRepository roleRepository,
            final ResourcePermissionRepository resourcePermissionRepository) {
        return new DefaultRoleService(roleRepository, resourcePermissionRepository);
    }

}

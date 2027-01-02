
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.role;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.framework.audit.domain.model.AuditDetails;
import com.bernardomg.security.adapter.inbound.jpa.repository.role.RoleSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.role.annotation.RoleWithCrudPermissions;
import com.bernardomg.security.adapter.test.config.role.factory.RoleConstants;
import com.bernardomg.security.domain.role.model.Role;
import com.bernardomg.security.domain.role.repository.RoleRepository;

@IntegrationTest
@DisplayName("JpaRoleRepository - findOne")
class ITRoleRepositoryFindOneAudit {

    @Autowired
    private RoleRepository       repository;

    @Autowired
    private RoleSpringRepository springRepository;

    @Test
    @DisplayName("When an existing role is read, then the audit information is returned")
    @RoleWithCrudPermissions
    void testFindOne_Audit() {
        final Optional<Role> result;
        final Instant        createdAt;

        // GIVEN
        createdAt = Objects.requireNonNull(springRepository.findByName(RoleConstants.NAME)
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing role must have a creation timestamp");

        // WHEN
        result = repository.findOne(RoleConstants.NAME);

        // THEN
        Assertions.assertThat(result)
            .as("The original audit information is returned")
            .map(Role::audit)
            .contains(new AuditDetails(createdAt, null, null, null));
    }

}

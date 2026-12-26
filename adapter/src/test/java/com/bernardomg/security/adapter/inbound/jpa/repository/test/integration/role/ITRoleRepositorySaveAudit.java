
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.role;

import java.time.Instant;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.repository.role.RoleSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.role.annotation.RoleWithCrudPermissions;
import com.bernardomg.security.adapter.test.config.role.factory.Roles;
import com.bernardomg.security.domain.role.model.Role;
import com.bernardomg.security.domain.role.repository.RoleRepository;

@IntegrationTest
@DisplayName("JpaRoleRepository - save")
class ITRoleRepositorySaveAudit {

    @Autowired
    private RoleRepository       repository;

    @Autowired
    private RoleSpringRepository springRepository;

    @Test
    @DisplayName("When saving an existing role, then the original creation timestamp is returned")
    @RoleWithCrudPermissions
    void testSave_Existing_RetainsCreatedAt() {
        final Role    role;
        final Role    saved;
        final Instant createdAt;

        // GIVEN
        role = Roles.withoutPermissions();
        createdAt = springRepository.findByName(role.name())
            .orElseThrow()
            .getAudit()
            .getCreatedAt();

        // WHEN
        saved = repository.save(role);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The original creation timestamp is retained")
            .isNotNull()
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When creating a role, then the creation timestamp is returned")
    void testSave_New_CreatedAt() {
        final Role role;
        final Role saved;

        // GIVEN
        role = Roles.withoutPermissions();

        // WHEN
        saved = repository.save(role);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The created role has a creation timestamp")
            .isNotNull();
    }

}

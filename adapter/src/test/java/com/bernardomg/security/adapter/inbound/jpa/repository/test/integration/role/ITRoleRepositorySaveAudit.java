
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.role;

import static org.mockito.BDDMockito.given;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.AuditorAware;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.bernardomg.security.adapter.inbound.jpa.repository.role.RoleSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.role.annotation.RoleWithCrudPermissions;
import com.bernardomg.security.adapter.test.config.role.factory.Roles;
import com.bernardomg.security.adapter.test.config.user.annotation.OnlyUser;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;
import com.bernardomg.security.domain.role.model.Role;
import com.bernardomg.security.domain.role.repository.RoleRepository;

@IntegrationTest
@DisplayName("JpaRoleRepository - save")
class ITRoleRepositorySaveAudit {

    @MockitoBean
    private AuditorAware<Long>   auditorAware;

    @Autowired
    private RoleRepository       repository;

    @Autowired
    private RoleSpringRepository springRepository;

    @Test
    @DisplayName("When saving an existing role, then the original creation timestamp is preserved")
    @RoleWithCrudPermissions
    void testSave_Existing_RetainsCreatedAt_PersistedData() {
        final Role    role;
        final Instant createdAt;

        // GIVEN
        role = Roles.withoutPermissions();
        createdAt = Objects.requireNonNull(springRepository.findByName(role.name())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing role must have a creation timestamp");

        // WHEN
        repository.save(role);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The original creation timestamp is preserved")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When saving an existing role, then the original creation timestamp is returned")
    @RoleWithCrudPermissions
    void testSave_Existing_RetainsCreatedAt_ReturnedData() {
        final Role    role;
        final Role    saved;
        final Instant createdAt;

        // GIVEN
        role = Roles.withoutPermissions();
        createdAt = Objects.requireNonNull(springRepository.findByName(role.name())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing role must have a creation timestamp");

        // WHEN
        saved = repository.save(role);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The original creation timestamp is retained")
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

    @Test
    @DisplayName("When a role is created by an auditor, then the creator is recorded")
    @OnlyUser
    void testSave_New_CreatedBy() {
        final Role role;

        // GIVEN
        role = Roles.withoutPermissions();
        given(auditorAware.getCurrentAuditor()).willReturn(Optional.of(UserConstants.ID));

        // WHEN
        repository.save(role);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new role records the current auditor as creator")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedById())
            .isEqualTo(UserConstants.ID);
    }

    @Test
    @DisplayName("When creating a role, then the update timestamp is absent")
    void testSave_New_NoUpdatedAt() {
        final Role role;

        // GIVEN
        role = Roles.withoutPermissions();

        // WHEN
        repository.save(role);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new role has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

}

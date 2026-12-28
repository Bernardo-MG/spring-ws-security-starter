
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.role;

import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.model.role.RoleEntity;
import com.bernardomg.security.adapter.inbound.jpa.repository.role.RoleSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.permission.annotation.CrudPermissions;
import com.bernardomg.security.adapter.test.config.role.annotation.RoleWithCrudPermissions;
import com.bernardomg.security.adapter.test.config.role.annotation.RoleWithoutPermissions;
import com.bernardomg.security.adapter.test.config.role.factory.RoleEntities;
import com.bernardomg.security.adapter.test.config.role.factory.Roles;
import com.bernardomg.security.domain.permission.exception.MissingResourcePermissionException;
import com.bernardomg.security.domain.role.model.Role;
import com.bernardomg.security.domain.role.repository.RoleRepository;

@IntegrationTest
@DisplayName("JpaRoleRepository - save")
class ITRoleRepositorySave {

    @Autowired
    private RoleRepository       repository;

    @Autowired
    private RoleSpringRepository springRepository;

    @Test
    @DisplayName("When saving an existing role with added permissions, then the role is updated")
    @RoleWithoutPermissions
    @CrudPermissions
    void testSave_AddPermissions_PersistedData() {
        final List<RoleEntity> roles;
        final Role             role;

        // GIVEN
        role = Roles.withPermissions();

        // WHEN
        repository.save(role);

        // THEN
        roles = springRepository.findAll();

        Assertions.assertThat(roles)
            .as("When saving an existing role with added permissions, then the role is updated")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "permissions.id", "audit")
            .isEqualTo(RoleEntities.withPermissions());
    }

    @Test
    @DisplayName("When saving an existing role with added permissions, then the updated role is returned")
    @RoleWithoutPermissions
    @CrudPermissions
    void testSave_AddPermissions_ReturnedData() {
        final Role saved;
        final Role role;

        // GIVEN
        role = Roles.withPermissions();

        // WHEN
        saved = repository.save(role);

        // THEN
        Assertions.assertThat(saved)
            .as("When saving an existing role with added permissions, then the updated role is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Roles.withPermissions());
    }

    @Test
    @DisplayName("When a role contains a duplicate permission, then the permission is persisted once")
    @CrudPermissions
    void testSave_DuplicatePermission_Persisted() {
        final Role role;

        // GIVEN
        role = Roles.duplicatedPermission();

        // WHEN
        repository.save(role);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The role retains only one copy of the permission")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "permissions.id", "audit")
            .isEqualTo(RoleEntities.withPermission());
    }

    @Test
    @DisplayName("When a role contains a duplicate permission, then the permission is returned once")
    @CrudPermissions
    void testSave_DuplicatePermission_Returned() {
        final Role role;
        final Role saved;

        // GIVEN
        role = Roles.duplicatedPermission();

        // WHEN
        saved = repository.save(role);

        // THEN
        Assertions.assertThat(saved)
            .as("The role contains only the requested permission")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Roles.withSinglePermission());
    }

    @Test
    @DisplayName("When saving a role with a missing permission, then an exception is thrown")
    @RoleWithoutPermissions
    void testSave_MissingPermission() {
        final Role             role;
        final ThrowingCallable action;

        // GIVEN
        role = Roles.withSinglePermission();

        // WHEN
        action = () -> repository.save(role);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing permission is reported")
            .isInstanceOf(MissingResourcePermissionException.class);
    }

    @Test
    @DisplayName("When saving a role with a missing permission, then the role is unchanged")
    @RoleWithoutPermissions
    void testSave_MissingPermission_Unchanged() {
        final Role role;

        // GIVEN
        role = Roles.withSinglePermission();

        // WHEN
        Assertions.catchThrowable(() -> repository.save(role));

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The existing role is unchanged")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(RoleEntities.withoutPermissions());
    }

    @Test
    @DisplayName("When saving a role without permissions, then the role is persisted")
    void testSave_NoPermissions_PersistedData() {
        final List<RoleEntity> roles;
        final Role             role;

        // GIVEN
        role = Roles.withoutPermissions();

        // WHEN
        repository.save(role);

        // THEN
        roles = springRepository.findAll();

        Assertions.assertThat(roles)
            .as("When saving a role without permissions, then the role is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "audit")
            .isEqualTo(RoleEntities.withoutPermissions());
    }

    @Test
    @DisplayName("When saving a role, then the created role is returned")
    void testSave_NoPermissions_ReturnedData() {
        final Role saved;
        final Role role;

        // GIVEN
        role = Roles.withoutPermissions();

        // WHEN
        saved = repository.save(role);

        // THEN
        Assertions.assertThat(saved)
            .as("When saving a role, then the created role is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Roles.withoutPermissions());
    }

    @Test
    @DisplayName("When saving a new role, then the role is persisted")
    @CrudPermissions
    void testSave_PersistedData() {
        final List<RoleEntity> roles;
        final Role             role;

        // GIVEN
        role = Roles.withPermissions();

        // WHEN
        repository.save(role);

        // THEN
        roles = springRepository.findAll();

        Assertions.assertThat(roles)
            .as("When saving a new role, then the role is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "permissions.id", "permissions.roleId", "audit")
            .isEqualTo(RoleEntities.withPermissions());
    }

    @Test
    @DisplayName("When saving an existing role with removed permissions, then the role is updated")
    @RoleWithCrudPermissions
    void testSave_RemovePermissions_PersistedData() {
        final List<RoleEntity> roles;
        final Role             role;

        // GIVEN
        role = Roles.withoutPermissions();

        // WHEN
        repository.save(role);

        // THEN
        roles = springRepository.findAll();

        Assertions.assertThat(roles)
            .as("When saving an existing role with removed permissions, then the role is updated")
            .singleElement()
            .extracting(RoleEntity::getPermissions)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .isEmpty();
    }

    @Test
    @DisplayName("When saving an existing role with removed permissions, then the updated role is returned")
    @RoleWithCrudPermissions
    void testSave_RemovePermissions_ReturnedData() {
        final Role saved;
        final Role role;

        // GIVEN
        role = Roles.withoutPermissions();

        // WHEN
        saved = repository.save(role);

        // THEN
        Assertions.assertThat(saved)
            .as("When saving an existing role with removed permissions, then the updated role is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Roles.withoutPermissions());
    }

    @Test
    @DisplayName("When saving a new role, then the created role is returned")
    @CrudPermissions
    void testSave_ReturnedData() {
        final Role saved;
        final Role role;

        // GIVEN
        role = Roles.withPermissions();

        // WHEN
        saved = repository.save(role);

        // THEN
        Assertions.assertThat(saved)
            .as("When saving a new role, then the created role is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Roles.withPermissions());
    }

    @Test
    @DisplayName("When saving a role without permissions, then the role is persisted")
    @CrudPermissions
    void testSave_WithoutPermissions_PersistedData() {
        final List<RoleEntity> roles;
        final Role             role;

        // GIVEN
        role = Roles.withoutPermissions();

        // WHEN
        repository.save(role);

        // THEN
        roles = springRepository.findAll();

        Assertions.assertThat(roles)
            .as("When saving a role without permissions, then the role is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "permissions.roleId", "audit")
            .isEqualTo(RoleEntities.withoutPermissions());
    }

    @Test
    @DisplayName("When saving a role without permissions, then the role is returned")
    @CrudPermissions
    void testSave_WithoutPermissions_ReturnedData() {
        final Role saved;
        final Role role;

        // GIVEN
        role = Roles.withoutPermissions();

        // WHEN
        saved = repository.save(role);

        // THEN
        Assertions.assertThat(saved)
            .as("When saving a role without permissions, then the role is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Roles.withoutPermissions());
    }

    @Test
    @DisplayName("When saving a role with permissions, then the role is persisted")
    @CrudPermissions
    void testSave_WithPermissions_PersistedData() {
        final List<RoleEntity> roles;
        final Role             role;

        // GIVEN
        role = Roles.withPermissions();

        // WHEN
        repository.save(role);

        // THEN
        roles = springRepository.findAll();

        Assertions.assertThat(roles)
            .as("When saving a role with permissions, then the role is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "permissions.roleId", "permissions.id", "audit")
            .isEqualTo(RoleEntities.withPermissions());
    }

    @Test
    @DisplayName("When saving a role with permissions, then the role is returned")
    @CrudPermissions
    void testSave_WithPermissions_ReturnedData() {
        final Role saved;
        final Role role;

        // GIVEN
        role = Roles.withPermissions();

        // WHEN
        saved = repository.save(role);

        // THEN
        Assertions.assertThat(saved)
            .as("When saving a role with permissions, then the role is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Roles.withPermissions());
    }

}

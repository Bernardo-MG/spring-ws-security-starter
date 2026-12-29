
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.permission;

import java.util.Collection;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.model.permission.ResourcePermissionEntity;
import com.bernardomg.security.adapter.inbound.jpa.repository.permission.ResourcePermissionSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.permission.annotation.CreateAction;
import com.bernardomg.security.adapter.test.config.permission.annotation.CrudPermissions;
import com.bernardomg.security.adapter.test.config.permission.annotation.DataResource;
import com.bernardomg.security.adapter.test.config.permission.annotation.ResourceAndActions;
import com.bernardomg.security.adapter.test.config.permission.annotation.SinglePermission;
import com.bernardomg.security.adapter.test.config.permission.factory.ResourcePermissionEntities;
import com.bernardomg.security.adapter.test.config.permission.factory.ResourcePermissions;
import com.bernardomg.security.domain.permission.exception.MissingActionException;
import com.bernardomg.security.domain.permission.exception.MissingResourceException;
import com.bernardomg.security.domain.permission.model.ResourcePermission;
import com.bernardomg.security.domain.permission.repository.ResourcePermissionRepository;

@IntegrationTest
@DisplayName("JpaResourcePermissionRepository - saveAll")
class ITResourcePermissionRepositorySave {

    @Autowired
    private ResourcePermissionRepository       repository;

    @Autowired
    private ResourcePermissionSpringRepository resourcePermissionSpringRepository;

    @Test
    @DisplayName("When a new permission is supplied twice, then it is persisted once")
    @DataResource
    @CreateAction
    void testSaveAll_Duplicate_Persisted() {
        final ResourcePermission permission;

        // GIVEN
        permission = ResourcePermissions.create();

        // WHEN
        repository.saveAll(List.of(permission, permission));

        // THEN
        Assertions.assertThat(resourcePermissionSpringRepository.findAll())
            .as("Only one permission is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(ResourcePermissionEntities.create());
    }

    @Test
    @DisplayName("When a new permission is supplied twice, then it is returned once")
    @DataResource
    @CreateAction
    void testSaveAll_Duplicate_Returned() {
        final Collection<ResourcePermission> created;
        final ResourcePermission             permission;

        // GIVEN
        permission = ResourcePermissions.create();

        // WHEN
        created = repository.saveAll(List.of(permission, permission));

        // THEN
        Assertions.assertThat(created)
            .as("Only one permission is returned")
            .singleElement()
            .isEqualTo(ResourcePermissions.create());
    }

    @Test
    @DisplayName("When no data is saved, then nothing is persisted")
    @ResourceAndActions
    void testSaveAll_Empty() {
        final Iterable<ResourcePermissionEntity> permissions;

        // WHEN
        repository.saveAll(List.of());

        // THEN
        permissions = resourcePermissionSpringRepository.findAll();

        Assertions.assertThat(permissions)
            .as("No permissions are persisted")
            .isEmpty();
    }

    @Test
    @DisplayName("When saving an existing permission, then it is persisted")
    @SinglePermission
    void testSaveAll_Existing_Persisted() {
        final Iterable<ResourcePermissionEntity> permissions;
        final ResourcePermission                 permission;

        // GIVEN
        permission = ResourcePermissions.create();

        // WHEN
        repository.saveAll(List.of(permission));

        // THEN
        permissions = resourcePermissionSpringRepository.findAll();

        Assertions.assertThat(permissions)
            .as("The permission is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(ResourcePermissionEntities.create());
    }

    @Test
    @DisplayName("When saving an existing permission, then its identity is preserved")
    @SinglePermission
    void testSaveAll_Existing_RetainsIdentity() {
        final ResourcePermission permission;
        final Long               id;

        // GIVEN
        permission = ResourcePermissions.create();
        id = resourcePermissionSpringRepository.findAll()
            .getFirst()
            .getId();

        // WHEN
        repository.saveAll(List.of(permission));

        // THEN
        Assertions.assertThat(resourcePermissionSpringRepository.findAll())
            .as("The original permission identity is preserved")
            .singleElement()
            .extracting(ResourcePermissionEntity::getId)
            .isEqualTo(id);
    }

    @Test
    @DisplayName("When saving multiple existing permissions, then only the requested permissions are returned")
    @CrudPermissions
    void testSaveAll_ExistingMultiple_Returned() {
        final Collection<ResourcePermission> permissions;
        final Collection<ResourcePermission> saved;

        // GIVEN
        permissions = List.of(ResourcePermissions.create(), ResourcePermissions.read());

        // WHEN
        saved = repository.saveAll(permissions);

        // THEN
        Assertions.assertThat(saved)
            .as("The requested resource and action pairs are returned")
            .containsExactlyElementsOf(permissions);
    }

    @Test
    @DisplayName("When saving a permission with a missing action, then an exception is thrown")
    @DataResource
    void testSaveAll_MissingAction() {
        final ResourcePermission permission;
        final ThrowingCallable   action;

        // GIVEN
        permission = ResourcePermissions.create();

        // WHEN
        action = () -> repository.saveAll(List.of(permission));

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing action is reported")
            .isInstanceOf(MissingActionException.class);
    }

    @Test
    @DisplayName("When saving valid and invalid permissions, then no permission is persisted")
    @DataResource
    @CreateAction
    void testSaveAll_MissingAction_NotPersisted() {
        final Collection<ResourcePermission> permissions;

        // GIVEN
        permissions = List.of(ResourcePermissions.create(), ResourcePermissions.read());

        // WHEN
        Assertions.catchThrowable(() -> repository.saveAll(permissions));

        // THEN
        Assertions.assertThat(resourcePermissionSpringRepository.findAll())
            .as("No permission is persisted when an action is missing")
            .isEmpty();
    }

    @Test
    @DisplayName("When saving a permission with a missing resource, then an exception is thrown")
    @CreateAction
    void testSaveAll_MissingResource() {
        final ResourcePermission permission;
        final ThrowingCallable   action;

        // GIVEN
        permission = ResourcePermissions.create();

        // WHEN
        action = () -> repository.saveAll(List.of(permission));

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing resource is reported")
            .isInstanceOf(MissingResourceException.class);
    }

    @Test
    @DisplayName("When saving a permission, then it is persisted")
    @DataResource
    @CreateAction
    void testSaveAll_Persisted() {
        final Iterable<ResourcePermissionEntity> permissions;
        final ResourcePermission                 permission;

        // GIVEN
        permission = ResourcePermissions.create();

        // WHEN
        repository.saveAll(List.of(permission));

        // THEN
        permissions = resourcePermissionSpringRepository.findAll();

        Assertions.assertThat(permissions)
            .as("The permission is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(ResourcePermissionEntities.create());
    }

    @Test
    @DisplayName("When saving a permission, then it is returned")
    @DataResource
    @CreateAction
    void testSaveAll_Returned() {
        final Collection<ResourcePermission> created;
        final ResourcePermission             permission;

        // GIVEN
        permission = ResourcePermissions.create();

        // WHEN
        created = repository.saveAll(List.of(permission));

        // THEN
        Assertions.assertThat(created)
            .as("The permission is returned")
            .singleElement()
            .isEqualTo(ResourcePermissions.create());
    }

}

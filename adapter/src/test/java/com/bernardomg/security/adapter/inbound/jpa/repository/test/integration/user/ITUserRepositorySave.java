
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.user;

import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.model.user.UserEntity;
import com.bernardomg.security.adapter.inbound.jpa.repository.user.UserSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.role.annotation.AlternativeRole;
import com.bernardomg.security.adapter.test.config.user.annotation.EnabledUserWithRole;
import com.bernardomg.security.adapter.test.config.user.annotation.OnlyUser;
import com.bernardomg.security.adapter.test.config.user.factory.UserEntities;
import com.bernardomg.security.adapter.test.config.user.factory.Users;
import com.bernardomg.security.domain.role.exception.MissingRoleException;
import com.bernardomg.security.domain.user.model.User;
import com.bernardomg.security.domain.user.repository.UserRepository;

@IntegrationTest
@DisplayName("JpaUserRepository - save")
class ITUserRepositorySave {

    @Autowired
    private UserRepository       repository;

    @Autowired
    private UserSpringRepository userSpringRepository;

    @Test
    @DisplayName("When adding a role to a user, then the user is updated")
    @EnabledUserWithRole
    @AlternativeRole
    void testSave_AddRole_PersistedData() {
        final User             user;
        final List<UserEntity> entities;

        // GIVEN
        user = Users.addRole();

        // WHEN
        repository.save(user);

        // THEN
        entities = userSpringRepository.findAll();
        Assertions.assertThat(entities)
            .as("When adding a role to a user, then the user is updated")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "password", "roles.permissions.id", "audit", "roles.audit")
            .isEqualTo(UserEntities.additionalRole());
    }

    @Test
    @DisplayName("When adding a role to a user, then the updated user is returned")
    @EnabledUserWithRole
    @AlternativeRole
    void testSave_AddRole_Returned() {
        final User user;
        final User created;

        // GIVEN
        user = Users.addRole();

        // WHEN
        created = repository.save(user);

        // THEN
        Assertions.assertThat(created)
            .as("When adding a role to a user, then the updated user is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit", "roles.audit")
            .isEqualTo(Users.additionalRole());
    }

    @Test
    @DisplayName("When a user contains a duplicate role, then the role is persisted once")
    @EnabledUserWithRole
    void testSave_DuplicateRole_Persisted() {
        final User user;

        // GIVEN
        user = Users.duplicatedRole();

        // WHEN
        repository.save(user);

        // THEN
        Assertions.assertThat(userSpringRepository.findAll())
            .as("The user retains only one copy of the role")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "password", "roles.permissions.id", "audit", "roles.audit")
            .isEqualTo(UserEntities.enabled());
    }

    @Test
    @DisplayName("When a user contains a duplicate role, then the role is returned once")
    @EnabledUserWithRole
    void testSave_DuplicateRole_Returned() {
        final User user;
        final User saved;

        // GIVEN
        user = Users.duplicatedRole();

        // WHEN
        saved = repository.save(user);

        // THEN
        Assertions.assertThat(saved)
            .as("The user contains only one copy of the role")
            .usingRecursiveComparison()
            .ignoringFields("audit", "roles.audit")
            .isEqualTo(Users.enabled());
    }

    @Test
    @DisplayName("When saving a user with a missing role, then an exception is thrown")
    @EnabledUserWithRole
    void testSave_MissingRole() {
        final User             user;
        final ThrowingCallable action;

        // GIVEN
        user = Users.addRole();

        // WHEN
        action = () -> repository.save(user);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing role is reported")
            .isInstanceOf(MissingRoleException.class);
    }

    @Test
    @DisplayName("When saving a user with a missing role, then the user is unchanged")
    @EnabledUserWithRole
    void testSave_MissingRole_Unchanged() {
        final User user;

        // GIVEN
        user = Users.addRole();

        // WHEN
        Assertions.catchThrowable(() -> repository.save(user));

        // THEN
        Assertions.assertThat(userSpringRepository.findAll())
            .as("The existing user and role are unchanged")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "password", "audit", "roles.audit", "roles.permissions.id")
            .isEqualTo(UserEntities.enabled());
    }

    @Test
    @DisplayName("When changing the user's name, then the user is persisted")
    @OnlyUser
    void testSave_NameChange_PersistedData() {
        final User             user;
        final List<UserEntity> entities;

        // GIVEN
        user = Users.nameChangeWithoutRoles();

        // WHEN
        repository.save(user);

        // THEN
        entities = userSpringRepository.findAll();
        Assertions.assertThat(entities)
            .as("When changing the user's name, then the user is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "password", "audit", "roles.audit")
            .isEqualTo(UserEntities.nameChange());
    }

    @Test
    @DisplayName("When saving a new user, then the user is persisted")
    void testSave_PersistedData() {
        final User             user;
        final List<UserEntity> entities;

        // GIVEN
        user = Users.withoutRoles();

        // WHEN
        repository.save(user);

        // THEN
        entities = userSpringRepository.findAll();
        Assertions.assertThat(entities)
            .as("When saving a new user, then the user is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "password", "audit", "roles.audit")
            .isEqualTo(UserEntities.withoutRoles());
    }

    @Test
    @DisplayName("When removing a user's roles, then the user is updated")
    @EnabledUserWithRole
    void testSave_RemoveRoles_PersistedData() {
        final User             user;
        final List<UserEntity> entities;

        // GIVEN
        user = Users.withoutRoles();

        // WHEN
        repository.save(user);

        // THEN
        entities = userSpringRepository.findAll();
        Assertions.assertThat(entities)
            .as("When removing a user's roles, then the user is updated")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "password", "audit", "roles.audit")
            .isEqualTo(UserEntities.withoutRoles());
    }

    @Test
    @DisplayName("When removing a user's roles, then the updated user is returned")
    @EnabledUserWithRole
    void testSave_RemoveRoles_Returned() {
        final User user;
        final User created;

        // GIVEN
        user = Users.withoutRoles();

        // WHEN
        created = repository.save(user);

        // THEN
        Assertions.assertThat(created)
            .as("When removing a user's roles, then the updated user is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit", "roles.audit")
            .isEqualTo(Users.withoutRoles());
    }

    @Test
    @DisplayName("When saving a new user, then the created user is returned")
    void testSave_Returned() {
        final User user;
        final User created;

        // GIVEN
        user = Users.withoutRoles();

        // WHEN
        created = repository.save(user);

        // THEN
        Assertions.assertThat(created)
            .as("When saving a new user, then the created user is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Users.withoutRoles());
    }

    @Test
    @DisplayName("When saving a user without roles, then the user is updated")
    @OnlyUser
    void testSave_WithoutRoles_PersistedData() {
        final User             user;
        final List<UserEntity> entities;

        // GIVEN
        user = Users.withoutRoles();

        // WHEN
        repository.save(user);

        // THEN
        entities = userSpringRepository.findAll();
        Assertions.assertThat(entities)
            .as("When saving a user without roles, then the user is updated")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "password", "audit", "roles.audit")
            .isEqualTo(UserEntities.withoutRoles());
    }

    @Test
    @DisplayName("When saving a user without roles, then the user is returned")
    @OnlyUser
    void testSave_WithoutRoles_Returned() {
        final User user;
        final User created;

        // GIVEN
        user = Users.withoutRoles();

        // WHEN
        created = repository.save(user);

        // THEN
        Assertions.assertThat(created)
            .as("When saving a user without roles, then the user is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit", "roles.audit")
            .isEqualTo(Users.withoutRoles());
    }

    @Test
    @DisplayName("When saving a user with roles, then the user is updated")
    @EnabledUserWithRole
    void testSave_WithRoles_PersistedData() {
        final User             user;
        final List<UserEntity> entities;

        // GIVEN
        user = Users.enabled();

        // WHEN
        repository.save(user);

        // THEN
        entities = userSpringRepository.findAll();
        Assertions.assertThat(entities)
            .as("When saving a user with roles, then the user is updated")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "password", "roles.permissions.id", "audit", "roles.audit")
            .isEqualTo(UserEntities.enabled());
    }

    @Test
    @DisplayName("When saving a user with roles, then the user is returned")
    @EnabledUserWithRole
    void testSave_WithRoles_Returned() {
        final User user;
        final User created;

        // GIVEN
        user = Users.enabled();

        // WHEN
        created = repository.save(user);

        // THEN
        Assertions.assertThat(created)
            .as("When saving a user with roles, then the user is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit", "roles.audit")
            .isEqualTo(Users.enabled());
    }

}

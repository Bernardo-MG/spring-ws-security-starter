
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
import com.bernardomg.security.adapter.test.config.role.annotation.RoleWithPermission;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;
import com.bernardomg.security.adapter.test.config.user.factory.UserEntities;
import com.bernardomg.security.adapter.test.config.user.factory.Users;
import com.bernardomg.security.domain.role.exception.MissingRoleException;
import com.bernardomg.security.domain.user.model.User;
import com.bernardomg.security.domain.user.repository.UserRepository;

@IntegrationTest
@DisplayName("JpaUserRepository - save")
class ITUserRepositorySaveWithPassword {

    @Autowired
    private UserRepository       repository;

    @Autowired
    private UserSpringRepository userSpringRepository;

    @Test
    @DisplayName("When creating a user with a missing role, then an exception is thrown")
    void testSave_MissingRole() {
        final User             user;
        final ThrowingCallable action;

        // GIVEN
        user = Users.enabled();

        // WHEN
        action = () -> repository.save(user, UserConstants.ENCODED_PASSWORD);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing role is reported")
            .isInstanceOf(MissingRoleException.class);
    }

    @Test
    @DisplayName("When the user does not exist, then it is created")
    @RoleWithPermission
    void testSave_PersistedData() {
        final User             user;
        final List<UserEntity> entities;

        // GIVEN
        user = Users.enabled();

        // WHEN
        repository.save(user, UserConstants.ENCODED_PASSWORD);

        // THEN
        entities = userSpringRepository.findAll();
        Assertions.assertThat(entities)
            .as("The created user is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "password", "roles.id", "roles.permissions.id", "audit", "roles.audit")
            .isEqualTo(UserEntities.enabled());
    }

    @Test
    @DisplayName("When a user is created with a password, then it is returned")
    @RoleWithPermission
    void testSave_ReturnedData() {
        final User user;
        final User created;

        // GIVEN
        user = Users.enabled();

        // WHEN
        created = repository.save(user, UserConstants.ENCODED_PASSWORD);

        // THEN
        Assertions.assertThat(created)
            .as("The created user is returned")
            .usingRecursiveComparison()
            .ignoringFields("audit", "roles.audit")
            .isEqualTo(Users.enabled());
    }

}

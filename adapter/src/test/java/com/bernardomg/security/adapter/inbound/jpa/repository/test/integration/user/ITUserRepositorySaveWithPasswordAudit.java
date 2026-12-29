
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.user;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.repository.user.UserSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;
import com.bernardomg.security.adapter.test.config.user.factory.Users;
import com.bernardomg.security.domain.user.model.User;
import com.bernardomg.security.domain.user.repository.UserRepository;

@IntegrationTest
@DisplayName("JpaUserRepository - save")
class ITUserRepositorySaveWithPasswordAudit {

    @Autowired
    private UserRepository       repository;

    @Autowired
    private UserSpringRepository springRepository;

    @Test
    @DisplayName("When creating a user with a password, then the creation timestamp is returned")
    void testSave_New_CreatedAt() {
        final User user;
        final User saved;

        // GIVEN
        user = Users.withoutRoles();

        // WHEN
        saved = repository.save(user, UserConstants.ENCODED_PASSWORD);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The created user has a creation timestamp")
            .isNotNull();
    }

    @Test
    @DisplayName("When creating a user with a password, then the update timestamp is absent")
    void testSave_New_NoUpdatedAt() {
        final User user;

        // GIVEN
        user = Users.withoutRoles();

        // WHEN
        repository.save(user, UserConstants.ENCODED_PASSWORD);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new user has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

}

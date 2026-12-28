
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.user;

import java.time.Instant;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.repository.user.UserSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.user.annotation.OnlyUser;
import com.bernardomg.security.adapter.test.config.user.factory.Users;
import com.bernardomg.security.domain.user.model.User;
import com.bernardomg.security.domain.user.repository.UserRepository;

@IntegrationTest
@DisplayName("JpaUserRepository - save")
class ITUserRepositorySaveAudit {

    @Autowired
    private UserRepository       repository;

    @Autowired
    private UserSpringRepository springRepository;

    @Test
    @DisplayName("When saving an existing user, then the original creation timestamp is returned")
    @OnlyUser
    void testSave_Existing_RetainsCreatedAt() {
        final User    user;
        final User    saved;
        final Instant createdAt;

        // GIVEN
        user = Users.nameChangeWithoutRoles();
        createdAt = springRepository.findByUsername(user.username())
            .orElseThrow()
            .getAudit()
            .getCreatedAt();

        // WHEN
        saved = repository.save(user);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The original creation timestamp is retained")
            .isNotNull()
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When saving a user with a changed name, then the update timestamp is recorded")
    @OnlyUser
    void testSave_NameChange_UpdatedAt() {
        final User user;

        // GIVEN
        user = Users.nameChangeWithoutRoles();

        // WHEN
        repository.save(user);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The updated user has an update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

    @Test
    @DisplayName("When creating a user, then the creation timestamp is returned")
    void testSave_New_CreatedAt() {
        final User user;
        final User saved;

        // GIVEN
        user = Users.withoutRoles();

        // WHEN
        saved = repository.save(user);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The created user has a creation timestamp")
            .isNotNull();
    }

}

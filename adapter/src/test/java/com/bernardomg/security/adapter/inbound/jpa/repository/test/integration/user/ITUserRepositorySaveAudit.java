
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.user;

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

import com.bernardomg.security.adapter.inbound.jpa.repository.user.UserSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.user.annotation.OnlyUser;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;
import com.bernardomg.security.adapter.test.config.user.factory.Users;
import com.bernardomg.security.domain.user.model.User;
import com.bernardomg.security.domain.user.repository.UserRepository;

@IntegrationTest
@DisplayName("JpaUserRepository - save")
class ITUserRepositorySaveAudit {

    @MockitoBean
    private AuditorAware<Long>   auditorAware;

    @Autowired
    private UserRepository       repository;

    @Autowired
    private UserSpringRepository springRepository;

    @Test
    @DisplayName("When saving an existing user, then the original creation timestamp is preserved")
    @OnlyUser
    void testSave_Existing_RetainsCreatedAt_PersistedData() {
        final User    user;
        final Instant createdAt;

        // GIVEN
        user = Users.nameChangeWithoutRoles();
        createdAt = Objects.requireNonNull(springRepository.findByUsername(user.username())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing user must have a creation timestamp");

        // WHEN
        repository.save(user);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The original creation timestamp is preserved")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getCreatedAt())
            .isEqualTo(createdAt);
    }

    @Test
    @DisplayName("When saving an existing user, then the original creation timestamp is returned")
    @OnlyUser
    void testSave_Existing_RetainsCreatedAt_ReturnedData() {
        final User    user;
        final User    saved;
        final Instant createdAt;

        // GIVEN
        user = Users.nameChangeWithoutRoles();
        createdAt = Objects.requireNonNull(springRepository.findByUsername(user.username())
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing user must have a creation timestamp");

        // WHEN
        saved = repository.save(user);

        // THEN
        Assertions.assertThat(saved.audit()
            .createdAt())
            .as("The original creation timestamp is retained")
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
    @DisplayName("When a user is updated by an auditor, then the updater is recorded")
    @OnlyUser
    void testSave_NameChange_UpdatedBy() {
        final User user;

        // GIVEN
        user = Users.nameChangeWithoutRoles();
        given(auditorAware.getCurrentAuditor()).willReturn(Optional.of(UserConstants.ID));

        // WHEN
        repository.save(user);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The updated user records the current auditor as updater")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedById())
            .isEqualTo(UserConstants.ID);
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

    @Test
    @DisplayName("When creating a user, then the update timestamp is absent")
    void testSave_New_NoUpdatedAt() {
        final User user;

        // GIVEN
        user = Users.withoutRoles();

        // WHEN
        repository.save(user);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The new user has no update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNull();
    }

}


package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.user;

import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.model.user.UserEntity;
import com.bernardomg.security.adapter.inbound.jpa.repository.user.UserSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.user.annotation.EnabledUserWithRole;
import com.bernardomg.security.adapter.test.config.user.annotation.MaxLoginAttemptsUser;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;
import com.bernardomg.security.domain.user.repository.UserRepository;

@IntegrationTest
@DisplayName("JpaUserRepository - increaseLoginAttempts")
class ITUserRepositoryIncreaseLoginAttempts {

    @Autowired
    private UserRepository       userRepository;

    @Autowired
    private UserSpringRepository userSpringRepository;

    @Test
    @DisplayName("When increasing attempts for a user with login attempts, then the updated attempts are persisted")
    @MaxLoginAttemptsUser
    void testIncreaseLoginAttempts_MaxAttempts_PersistedData() {
        final List<UserEntity> users;

        // WHEN
        userRepository.increaseLoginAttempts(UserConstants.USERNAME);

        // THEN
        users = userSpringRepository.findAll();
        Assertions.assertThat(users)
            .as("users")
            .singleElement()
            .extracting(UserEntity::getLoginAttempts)
            .as("login attempts")
            .isEqualTo(UserConstants.MAX_LOGIN_ATTEMPTS + 1);
    }

    @Test
    @DisplayName("When increasing attempts for a user with login attempts, then the updated attempts are returned")
    @MaxLoginAttemptsUser
    void testIncreaseLoginAttempts_MaxAttempts_ReturnedData() {
        final int attempts;

        // WHEN
        attempts = userRepository.increaseLoginAttempts(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(attempts)
            .as("attempts")
            .isEqualTo(UserConstants.MAX_LOGIN_ATTEMPTS + 1);
    }

    @Test
    @DisplayName("When increasing attempts for a user without login attempts, then one attempt is persisted")
    @EnabledUserWithRole
    void testIncreaseLoginAttempts_NoAttempts_PersistedData() {
        final List<UserEntity> users;

        // WHEN
        userRepository.increaseLoginAttempts(UserConstants.USERNAME);

        // THEN
        users = userSpringRepository.findAll();
        Assertions.assertThat(users)
            .as("users")
            .singleElement()
            .extracting(UserEntity::getLoginAttempts)
            .as("login attempts")
            .isEqualTo(1);
    }

    @Test
    @DisplayName("When increasing attempts for a user without login attempts, then one attempt is returned")
    @EnabledUserWithRole
    void testIncreaseLoginAttempts_NoAttempts_ReturnedData() {
        final int attempts;

        // WHEN
        attempts = userRepository.increaseLoginAttempts(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(attempts)
            .as("attempts")
            .isEqualTo(1);
    }

    @Test
    @DisplayName("When the user does not exist, then minus one is returned")
    void testIncreaseLoginAttempts_NoData_ReturnedData() {
        final int attempts;

        // WHEN
        attempts = userRepository.increaseLoginAttempts(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(attempts)
            .as("attempts")
            .isEqualTo(-1);
    }

}

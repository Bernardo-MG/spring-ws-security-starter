
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.user;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.user.annotation.EnabledUserWithRole;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;
import com.bernardomg.security.domain.user.repository.UserRepository;

@IntegrationTest
@DisplayName("JpaUserRepository - findIdByUsername")
class ITUserRepositoryFindIdByUsername {

    @Autowired
    private UserRepository repository;

    @Test
    @DisplayName("When looking up an enabled user by username, then its id is returned")
    @EnabledUserWithRole
    void testFindIdByUsername_Enabled() {
        final Optional<Long> result;

        // WHEN
        result = repository.findIdByUsername(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(result)
            .as("When looking up an enabled user by username, then its id is returned (result)")
            .contains(UserConstants.ID);
    }

    @Test
    @DisplayName("When no user matches the username, then nothing is returned")
    void testFindIdByUsername_NoData() {
        final Optional<Long> result;

        // WHEN
        result = repository.findIdByUsername(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(result)
            .as("When no user matches the username, then nothing is returned (result)")
            .isEmpty();
    }

}

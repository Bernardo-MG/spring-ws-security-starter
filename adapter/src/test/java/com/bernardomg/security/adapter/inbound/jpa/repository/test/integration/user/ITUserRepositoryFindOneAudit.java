
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.user;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.framework.audit.domain.model.AuditDetails;
import com.bernardomg.security.adapter.inbound.jpa.repository.user.UserSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.user.annotation.OnlyUser;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;
import com.bernardomg.security.domain.user.model.User;
import com.bernardomg.security.domain.user.repository.UserRepository;

@IntegrationTest
@DisplayName("JpaUserRepository - findOne")
class ITUserRepositoryFindOneAudit {

    @Autowired
    private UserRepository       repository;

    @Autowired
    private UserSpringRepository springRepository;

    @Test
    @DisplayName("When an existing user is read, then the audit information is returned")
    @OnlyUser
    void testFindOne_Audit() {
        final Optional<User> result;
        final Instant        createdAt;

        // GIVEN
        createdAt = Objects.requireNonNull(springRepository.findByUsername(UserConstants.USERNAME)
            .orElseThrow()
            .getAudit()
            .getCreatedAt(), "The existing user must have a creation timestamp");

        // WHEN
        result = repository.findOne(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(result)
            .as("The original audit information is returned")
            .map(User::audit)
            .contains(new AuditDetails(createdAt, null, null, null));
    }

}

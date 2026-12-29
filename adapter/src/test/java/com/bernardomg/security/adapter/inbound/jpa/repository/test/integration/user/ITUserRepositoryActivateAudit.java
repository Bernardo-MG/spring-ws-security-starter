
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.user;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.repository.user.UserSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.user.annotation.NewlyCreated;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;
import com.bernardomg.security.domain.user.repository.UserRepository;

@IntegrationTest
@DisplayName("JpaUserRepository - activate")
class ITUserRepositoryActivateAudit {

    @Autowired
    private UserRepository       repository;

    @Autowired
    private UserSpringRepository springRepository;

    @Test
    @DisplayName("When a user is activated, then the update timestamp is recorded")
    @NewlyCreated
    void testActivate_UpdatedAt() {
        // WHEN
        repository.activate(UserConstants.USERNAME, UserConstants.ENCODED_NEW_PASSWORD);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The updated user has an update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}


package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.user;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.repository.user.UserSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.user.annotation.MaxLoginAttemptsUser;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;
import com.bernardomg.security.domain.user.repository.UserRepository;

@IntegrationTest
@DisplayName("JpaUserRepository - clearLoginAttempts")
class ITUserRepositoryClearLoginAttemptsAudit {

    @Autowired
    private UserRepository       repository;

    @Autowired
    private UserSpringRepository springRepository;

    @Test
    @DisplayName("When login attempts are cleared, then the update timestamp is recorded")
    @MaxLoginAttemptsUser
    void testClearLoginAttempts_UpdatedAt() {
        // WHEN
        repository.clearLoginAttempts(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The updated user has an update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}


package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.user;

import java.util.Collection;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.model.user.UserTokenEntity;
import com.bernardomg.security.adapter.inbound.jpa.repository.user.UserTokenSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.token.annotation.ActiveToken;
import com.bernardomg.security.adapter.test.config.user.annotation.EnabledUserWithoutRole;
import com.bernardomg.security.adapter.test.config.user.factory.UserTokenEntities;
import com.bernardomg.security.adapter.test.config.user.factory.UserTokens;
import com.bernardomg.security.domain.user.exception.MissingUsernameException;
import com.bernardomg.security.domain.user.model.UserToken;
import com.bernardomg.security.domain.user.repository.UserTokenRepository;

@IntegrationTest
@DisplayName("JpaUserTokenRepository - save")
class ITUserTokenRepositorySave {

    @Autowired
    private UserTokenRepository       repository;

    @Autowired
    private UserTokenSpringRepository springRepository;

    @Test
    @DisplayName("When saving an existing token, then its identity is preserved")
    @EnabledUserWithoutRole
    @ActiveToken
    void testSave_Existing_RetainsIdentity() {
        final UserToken token;
        final Long      id;

        // GIVEN
        token = UserTokens.revoked();
        id = springRepository.findAll()
            .getFirst()
            .getId();

        // WHEN
        repository.save(token);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The original token identity is preserved")
            .singleElement()
            .extracting(UserTokenEntity::getId)
            .isEqualTo(id);
    }

    @Test
    @DisplayName("When saving an existing token, then it is updated")
    @EnabledUserWithoutRole
    @ActiveToken
    void testSave_Existing_Updated() {
        final Collection<UserTokenEntity> tokens;

        // WHEN
        repository.save(UserTokens.revoked());

        // THEN
        tokens = springRepository.findAll();

        Assertions.assertThat(tokens)
            .as("The existing token is updated")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(UserTokenEntities.revoked());
    }

    @Test
    @DisplayName("When saving a token for a nonexistent user, then an exception is thrown")
    void testSave_MissingUser() {
        final UserToken        token;
        final ThrowingCallable action;

        // GIVEN
        token = UserTokens.valid();

        // WHEN
        action = () -> repository.save(token);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing token owner is reported")
            .isInstanceOf(MissingUsernameException.class);
    }

    @Test
    @DisplayName("When saving a token, then it is persisted")
    @EnabledUserWithoutRole
    void testSave_Persisted() {
        final Collection<UserTokenEntity> tokens;

        // WHEN
        repository.save(UserTokens.valid());

        // THEN
        tokens = springRepository.findAll();

        Assertions.assertThat(tokens)
            .as("The token is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(UserTokenEntities.valid());
    }

    @Test
    @DisplayName("When saving a token, then it is returned")
    @EnabledUserWithoutRole
    void testSave_Returned() {
        final UserToken token;

        // WHEN
        token = repository.save(UserTokens.valid());

        // THEN
        Assertions.assertThat(token)
            .as("The token is returned")
            .isEqualTo(UserTokens.valid());
    }

}


package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.user;

import java.util.Collection;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.jwt.factory.Tokens;
import com.bernardomg.security.adapter.test.config.token.annotation.ActiveToken;
import com.bernardomg.security.adapter.test.config.token.annotation.RevokedToken;
import com.bernardomg.security.adapter.test.config.user.annotation.EnabledUserWithoutRole;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;
import com.bernardomg.security.adapter.test.config.user.factory.UserTokens;
import com.bernardomg.security.domain.user.model.UserToken;
import com.bernardomg.security.domain.user.repository.UserTokenRepository;

@IntegrationTest
@DisplayName("JpaUserTokenRepository - findAllNotRevoked")
class ITUserTokenRepositoryFindAllNotRevoked {

    @Autowired
    private UserTokenRepository repository;

    @Test
    @DisplayName("When an active token exists in scope, then it is returned")
    @EnabledUserWithoutRole
    @ActiveToken
    void testFindAllNotRevoked_Active() {
        final Collection<UserToken> tokens;

        // WHEN
        tokens = repository.findAllNotRevoked(UserConstants.USERNAME, Tokens.SCOPE);

        // THEN
        Assertions.assertThat(tokens)
            .as("The matching active token is returned")
            .singleElement()
            .usingRecursiveComparison()
            .isEqualTo(UserTokens.valid());
    }

    @Test
    @DisplayName("When the user does not exist, then nothing is returned")
    void testFindAllNotRevoked_MissingUser() {
        final Collection<UserToken> tokens;

        // WHEN
        tokens = repository.findAllNotRevoked(UserConstants.USERNAME, Tokens.SCOPE);

        // THEN
        Assertions.assertThat(tokens)
            .as("No tokens are returned for the missing user")
            .isEmpty();
    }

    @Test
    @DisplayName("When a user has no tokens, then nothing is returned")
    @EnabledUserWithoutRole
    void testFindAllNotRevoked_NoData() {
        final Collection<UserToken> tokens;

        // WHEN
        tokens = repository.findAllNotRevoked(UserConstants.USERNAME, Tokens.SCOPE);

        // THEN
        Assertions.assertThat(tokens)
            .as("No matching tokens are returned")
            .isEmpty();
    }

    @Test
    @DisplayName("When a token belongs to another scope, then it is not returned")
    @EnabledUserWithoutRole
    @ActiveToken
    void testFindAllNotRevoked_OtherScope() {
        final Collection<UserToken> tokens;

        // WHEN
        tokens = repository.findAllNotRevoked(UserConstants.USERNAME, Tokens.ALTERNATIVE_SCOPE);

        // THEN
        Assertions.assertThat(tokens)
            .as("The token in the other scope is not returned")
            .isEmpty();
    }

    @Test
    @DisplayName("When a token is revoked, then it is not returned")
    @EnabledUserWithoutRole
    @RevokedToken
    void testFindAllNotRevoked_Revoked() {
        final Collection<UserToken> tokens;

        // WHEN
        tokens = repository.findAllNotRevoked(UserConstants.USERNAME, Tokens.SCOPE);

        // THEN
        Assertions.assertThat(tokens)
            .as("No matching tokens are returned")
            .isEmpty();
    }

}


package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.user;

import java.util.Collection;
import java.util.List;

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
@DisplayName("JpaUserTokenRepository - saveAll")
class ITUserTokenRepositorySaveAll {

    @Autowired
    private UserTokenRepository       repository;

    @Autowired
    private UserTokenSpringRepository springRepository;

    @Test
    @DisplayName("When saving conflicting values for the same token, then the first value is returned")
    @EnabledUserWithoutRole
    void testSaveAll_Duplicated_FirstReturned() {
        final Collection<UserToken> tokens;
        final Collection<UserToken> saved;

        // GIVEN
        tokens = List.of(UserTokens.valid(), UserTokens.revoked());

        // WHEN
        saved = repository.saveAll(tokens);

        // THEN
        Assertions.assertThat(saved)
            .as("Only the first token value is returned")
            .singleElement()
            .isEqualTo(UserTokens.valid());
    }

    @Test
    @DisplayName("When saving duplicate tokens, then only one token is persisted")
    @EnabledUserWithoutRole
    void testSaveAll_Duplicated_SinglePersisted() {
        final Collection<UserTokenEntity> tokens;

        // WHEN
        repository.saveAll(List.of(UserTokens.valid(), UserTokens.valid()));

        // THEN
        tokens = springRepository.findAll();

        Assertions.assertThat(tokens)
            .as("Only one token is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(UserTokenEntities.valid());
    }

    @Test
    @DisplayName("When saving duplicate tokens, then only one token is returned")
    @EnabledUserWithoutRole
    void testSaveAll_Duplicated_SingleReturned() {
        final Collection<UserToken> tokens;

        // WHEN
        tokens = repository.saveAll(List.of(UserTokens.valid(), UserTokens.valid()));

        // THEN
        Assertions.assertThat(tokens)
            .as("Only one token is returned")
            .singleElement()
            .isEqualTo(UserTokens.valid());
    }

    @Test
    @DisplayName("When saving an existing token, then its identity is preserved")
    @EnabledUserWithoutRole
    @ActiveToken
    void testSaveAll_Existing_RetainsIdentity() {
        final UserToken token;
        final Long      id;

        // GIVEN
        token = UserTokens.revoked();
        id = springRepository.findAll()
            .getFirst()
            .getId();

        // WHEN
        repository.saveAll(List.of(token));

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The original token identity is preserved")
            .singleElement()
            .extracting(UserTokenEntity::getId)
            .isEqualTo(id);
    }

    @Test
    @DisplayName("When revoking an existing token in a bulk save, then the revocation is persisted")
    @EnabledUserWithoutRole
    @ActiveToken
    void testSaveAll_Existing_Updated() {
        final UserToken token;

        // GIVEN
        token = UserTokens.revoked();

        // WHEN
        repository.saveAll(List.of(token));

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The existing token is revoked")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(UserTokenEntities.revoked());
    }

    @Test
    @DisplayName("When saving a token for a nonexistent user, then an exception is thrown")
    void testSaveAll_MissingUser() {
        final UserToken        token;
        final ThrowingCallable action;

        // GIVEN
        token = UserTokens.valid();

        // WHEN
        action = () -> repository.saveAll(List.of(token));

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing token owner is reported")
            .isInstanceOf(MissingUsernameException.class);
    }

    @Test
    @DisplayName("When saving tokens with a valid and a missing owner, then an exception is thrown")
    @EnabledUserWithoutRole
    void testSaveAll_MixedOwners_MissingUser() {
        final Collection<UserToken> tokens;
        final ThrowingCallable      action;

        // GIVEN
        tokens = List.of(UserTokens.valid(), UserTokens.alternativeOwner());

        // WHEN
        action = () -> repository.saveAll(tokens);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing token owner is reported")
            .isInstanceOf(MissingUsernameException.class);
    }

    @Test
    @DisplayName("When saving tokens with a valid and a missing owner, then no token is persisted")
    @EnabledUserWithoutRole
    void testSaveAll_MixedOwners_NotPersisted() {
        final Collection<UserToken> tokens;

        // GIVEN
        tokens = List.of(UserTokens.valid(), UserTokens.alternativeOwner());

        // WHEN
        Assertions.catchThrowable(() -> repository.saveAll(tokens));

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("No token is persisted when an owner is missing")
            .isEmpty();
    }

    @Test
    @DisplayName("When saving multiple tokens, then they are persisted")
    @EnabledUserWithoutRole
    void testSaveAll_Multiple_Persisted() {
        final Collection<UserTokenEntity> tokens;

        // WHEN
        repository.saveAll(List.of(UserTokens.valid(), UserTokens.alternative()));

        // THEN
        tokens = springRepository.findAll();

        Assertions.assertThat(tokens)
            .as("Both tokens are persisted")
            .usingRecursiveComparison()
            .ignoringFields("id")
            .ignoringCollectionOrder()
            .isEqualTo(List.of(UserTokenEntities.valid(), UserTokenEntities.alternative()));
    }

    @Test
    @DisplayName("When saving multiple tokens, then they are returned")
    @EnabledUserWithoutRole
    void testSaveAll_Multiple_Returned() {
        final Collection<UserToken> tokens;

        // WHEN
        tokens = repository.saveAll(List.of(UserTokens.valid(), UserTokens.alternative()));

        // THEN
        Assertions.assertThat(tokens)
            .as("Both tokens are returned")
            .containsExactlyInAnyOrder(UserTokens.valid(), UserTokens.alternative());
    }

}

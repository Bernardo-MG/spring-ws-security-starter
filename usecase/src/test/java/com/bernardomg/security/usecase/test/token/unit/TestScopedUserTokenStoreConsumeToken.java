
package com.bernardomg.security.usecase.test.token.unit;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.security.domain.user.exception.ConsumedTokenException;
import com.bernardomg.security.domain.user.exception.ExpiredTokenException;
import com.bernardomg.security.domain.user.exception.MissingUserTokenException;
import com.bernardomg.security.domain.user.exception.RevokedTokenException;
import com.bernardomg.security.domain.user.model.UserToken;
import com.bernardomg.security.domain.user.repository.UserRepository;
import com.bernardomg.security.domain.user.repository.UserTokenRepository;
import com.bernardomg.security.usecase.test.user.config.factory.UserTokenConstants;
import com.bernardomg.security.usecase.test.user.config.factory.UserTokens;
import com.bernardomg.security.usecase.token.ScopedUserTokenStore;

@ExtendWith(MockitoExtension.class)
@DisplayName("ScopedUserTokenStore - consumeToken")
class TestScopedUserTokenStoreConsumeToken {

    private ScopedUserTokenStore store;

    @Mock
    private UserRepository       userRepository;

    @Mock
    private UserTokenRepository  userTokenRepository;

    @BeforeEach
    void setUp() {
        store = new ScopedUserTokenStore(userTokenRepository, userRepository, UserTokenConstants.SCOPE,
            UserTokenConstants.VALIDITY, UserTokenConstants.NAME);
    }

    @Test
    @DisplayName("When a valid token is consumed, then the consumed token is saved")
    void testConsumeToken() {
        final ArgumentCaptor<UserToken> saved;

        // GIVEN
        saved = ArgumentCaptor.forClass(UserToken.class);
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.of(UserTokens.valid()));

        // WHEN
        store.consumeToken(UserTokenConstants.TOKEN);

        // THEN
        then(userTokenRepository).should()
            .save(saved.capture());

        Assertions.assertThat(saved.getValue())
            .as("The consumed token retains its other fields")
            .usingRecursiveComparison()
            .isEqualTo(UserTokens.consumed());
    }

    @Test
    @DisplayName("When the token is already consumed, then consumption is rejected")
    void testConsumeToken_AlreadyConsumed() {
        final ThrowingCallable action;

        // GIVEN
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.of(UserTokens.consumed()));

        // WHEN
        action = () -> store.consumeToken(UserTokenConstants.TOKEN);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The already consumed token cannot be consumed")
            .isInstanceOf(ConsumedTokenException.class);
    }

    @Test
    @DisplayName("When the token is expired, then consumption is rejected")
    void testConsumeToken_Expired() {
        final ThrowingCallable action;

        // GIVEN
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.of(UserTokens.expired()));

        // WHEN
        action = () -> store.consumeToken(UserTokenConstants.TOKEN);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The expired token cannot be consumed")
            .isInstanceOf(ExpiredTokenException.class);
    }

    @Test
    @DisplayName("When the token is missing, then consumption is rejected")
    void testConsumeToken_MissingToken() {
        final ThrowingCallable action;

        // GIVEN
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.empty());

        // WHEN
        action = () -> store.consumeToken(UserTokenConstants.TOKEN);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing token cannot be consumed")
            .isInstanceOf(MissingUserTokenException.class);
    }

    @Test
    @DisplayName("When the token is from another scope, then consumption is rejected")
    void testConsumeToken_OtherScope() {
        final ThrowingCallable action;

        // GIVEN
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN))
            .willReturn(Optional.of(UserTokens.alternativeScope()));

        // WHEN
        action = () -> store.consumeToken(UserTokenConstants.TOKEN);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The token from another scope cannot be consumed")
            .isInstanceOf(MissingUserTokenException.class);
    }

    @Test
    @DisplayName("When the token is revoked, then consumption is rejected")
    void testConsumeToken_Revoked() {
        final ThrowingCallable action;

        // GIVEN
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.of(UserTokens.revoked()));

        // WHEN
        action = () -> store.consumeToken(UserTokenConstants.TOKEN);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The revoked token cannot be consumed")
            .isInstanceOf(RevokedTokenException.class);
    }

}

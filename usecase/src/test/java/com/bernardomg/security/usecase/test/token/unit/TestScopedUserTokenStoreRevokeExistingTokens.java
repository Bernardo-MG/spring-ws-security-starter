
package com.bernardomg.security.usecase.test.token.unit;

import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.security.domain.user.exception.MissingUsernameException;
import com.bernardomg.security.domain.user.model.UserToken;
import com.bernardomg.security.domain.user.repository.UserRepository;
import com.bernardomg.security.domain.user.repository.UserTokenRepository;
import com.bernardomg.security.usecase.test.user.config.factory.UserTokenConstants;
import com.bernardomg.security.usecase.test.user.config.factory.UserTokens;
import com.bernardomg.security.usecase.test.user.config.factory.Users;
import com.bernardomg.security.usecase.token.ScopedUserTokenStore;

@ExtendWith(MockitoExtension.class)
@DisplayName("ScopedUserTokenStore - revokeExistingTokens")
class TestScopedUserTokenStoreRevokeExistingTokens {

    @Captor
    private ArgumentCaptor<Collection<UserToken>> saved;

    private ScopedUserTokenStore                  store;

    @Mock
    private UserRepository                        userRepository;

    @Mock
    private UserTokenRepository                   userTokenRepository;

    @BeforeEach
    void setUp() {
        store = new ScopedUserTokenStore(userTokenRepository, userRepository, UserTokenConstants.SCOPE,
            UserTokenConstants.VALIDITY, UserTokenConstants.NAME);
    }

    @Test
    @DisplayName("When a token is not revoked, then it is saved as revoked")
    void testRevokeExistingTokens() {
        // GIVEN
        given(userRepository.findOne(UserTokenConstants.USERNAME)).willReturn(Optional.of(Users.enabled()));
        given(userTokenRepository.findAllNotRevoked(UserTokenConstants.USERNAME, UserTokenConstants.SCOPE))
            .willReturn(List.of(UserTokens.valid()));

        // WHEN
        store.revokeExistingTokens(UserTokenConstants.USERNAME);

        // THEN
        then(userTokenRepository).should()
            .saveAll(saved.capture());

        Assertions.assertThat(saved.getValue())
            .as("The token is revoked without changing its other fields")
            .singleElement()
            .usingRecursiveComparison()
            .isEqualTo(UserTokens.revoked());
    }

    @Test
    @DisplayName("When a consumed token is revoked, then it remains consumed")
    void testRevokeExistingTokens_Consumed() {
        // GIVEN
        given(userRepository.findOne(UserTokenConstants.USERNAME)).willReturn(Optional.of(Users.enabled()));
        given(userTokenRepository.findAllNotRevoked(UserTokenConstants.USERNAME, UserTokenConstants.SCOPE))
            .willReturn(List.of(UserTokens.consumed()));

        // WHEN
        store.revokeExistingTokens(UserTokenConstants.USERNAME);

        // THEN
        then(userTokenRepository).should()
            .saveAll(saved.capture());

        Assertions.assertThat(saved.getValue())
            .as("Revocation retains the consumed flag")
            .singleElement()
            .usingRecursiveComparison()
            .isEqualTo(UserTokens.consumed()
                .revoke());
    }

    @Test
    @DisplayName("When the user does not exist, then an exception is thrown")
    void testRevokeExistingTokens_MissingUser() {
        final ThrowingCallable action;

        // GIVEN
        given(userRepository.findOne(UserTokenConstants.USERNAME)).willReturn(Optional.empty());

        // WHEN
        action = () -> store.revokeExistingTokens(UserTokenConstants.USERNAME);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing token owner is reported")
            .isInstanceOf(MissingUsernameException.class);
    }

    @Test
    @DisplayName("When no active tokens exist, then no token is saved")
    void testRevokeExistingTokens_NoTokens() {
        // GIVEN
        given(userRepository.findOne(UserTokenConstants.USERNAME)).willReturn(Optional.of(Users.enabled()));
        given(userTokenRepository.findAllNotRevoked(UserTokenConstants.USERNAME, UserTokenConstants.SCOPE))
            .willReturn(List.of());

        // WHEN
        store.revokeExistingTokens(UserTokenConstants.USERNAME);

        // THEN
        then(userTokenRepository).should(never())
            .saveAll(anyCollection());
    }

}


package com.bernardomg.security.usecase.test.password.reset.service.unit;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.event.emitter.EventEmitter;
import com.bernardomg.security.domain.user.exception.DisabledUserException;
import com.bernardomg.security.domain.user.exception.ExpiredUserException;
import com.bernardomg.security.domain.user.exception.LockedUserException;
import com.bernardomg.security.domain.user.exception.MissingUsernameException;
import com.bernardomg.security.domain.user.repository.UserRepository;
import com.bernardomg.security.usecase.password.encrypt.PasswordEncrypter;
import com.bernardomg.security.usecase.password.reset.service.DefaultPasswordResetService;
import com.bernardomg.security.usecase.test.config.jwt.factory.Tokens;
import com.bernardomg.security.usecase.test.user.config.factory.UserConstants;
import com.bernardomg.security.usecase.test.user.config.factory.Users;
import com.bernardomg.security.usecase.token.TokenValidator;
import com.bernardomg.security.usecase.token.UserTokenStore;
import com.bernardomg.validation.domain.model.FieldFailure;
import com.bernardomg.validation.test.assertion.ValidationAssertions;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultPasswordResetService - changePassword")
class TestDefaultPasswordResetServiceChange {

    @Mock
    private EventEmitter                eventEmitter;

    @Mock
    private PasswordEncrypter           passwordEncrypter;

    @InjectMocks
    private DefaultPasswordResetService service;

    @Mock
    private UserTokenStore              tokenStore;

    @Mock
    private TokenValidator              tokenValidator;

    @Mock
    private UserRepository              userRepository;

    @Test
    @DisplayName("When changing the password of a disabled user, then an exception is thrown")
    void testChangePassword_Disabled() {
        final ThrowingCallable action;
        final Exception        exception;

        // GIVEN
        given(tokenStore.getUsername(Tokens.TOKEN)).willReturn(UserConstants.USERNAME);
        given(userRepository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.disabled()));

        // WHEN
        action = () -> service.changePassword(Tokens.TOKEN, UserConstants.NEW_PASSWORD);

        // THEN
        exception = Assertions.catchThrowableOfType(DisabledUserException.class, action);

        Assertions.assertThat(exception.getMessage())
            .as("exception message")
            .isEqualTo("User username is disabled");
    }

    @Test
    @DisplayName("When changing the password of an expired user, then an exception is thrown")
    void testChangePassword_Expired() {
        final ThrowingCallable action;
        final Exception        exception;

        // GIVEN
        given(tokenStore.getUsername(Tokens.TOKEN)).willReturn(UserConstants.USERNAME);
        given(userRepository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.expired()));

        // WHEN
        action = () -> service.changePassword(Tokens.TOKEN, UserConstants.NEW_PASSWORD);

        // THEN
        exception = Assertions.catchThrowableOfType(ExpiredUserException.class, action);

        Assertions.assertThat(exception.getMessage())
            .as("exception message")
            .isEqualTo("User username is expired");
    }

    @Test
    @DisplayName("When changing the password with invalid input, then an exception is thrown")
    void testChangePassword_InvalidPassword() {
        final ThrowingCallable action;
        final FieldFailure     failure;

        // WHEN
        action = () -> service.changePassword(Tokens.TOKEN, "abc");

        // THEN
        failure = new FieldFailure("tooWeak", "password", "password.tooWeak", "");

        ValidationAssertions.assertThatFieldFails(action, failure);
    }

    @Test
    @DisplayName("When changing the password of a locked user, then an exception is thrown")
    void testChangePassword_Locked() {
        final ThrowingCallable action;
        final Exception        exception;

        // GIVEN
        given(tokenStore.getUsername(Tokens.TOKEN)).willReturn(UserConstants.USERNAME);
        given(userRepository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.locked()));

        // WHEN
        action = () -> service.changePassword(Tokens.TOKEN, UserConstants.NEW_PASSWORD);

        // THEN
        exception = Assertions.catchThrowableOfType(LockedUserException.class, action);

        Assertions.assertThat(exception.getMessage())
            .as("exception message")
            .isEqualTo("User username is locked");
    }

    @Test
    @DisplayName("When changing the password of a nonexistent user, then an exception is thrown")
    void testChangePassword_NotExistingUser() {
        final ThrowingCallable action;
        final Exception        exception;

        // GIVEN
        given(tokenStore.getUsername(Tokens.TOKEN)).willReturn(UserConstants.USERNAME);

        // WHEN
        action = () -> service.changePassword(Tokens.TOKEN, UserConstants.NEW_PASSWORD);

        // THEN
        exception = Assertions.catchThrowableOfType(MissingUsernameException.class, action);

        Assertions.assertThat(exception.getMessage())
            .as("exception message")
            .isEqualTo("Missing username username for user");
    }

    @Test
    @DisplayName("When changing the password of an expired user, then the expired-password flag is reset")
    void testChangePassword_PasswordExpired_ResetsPassword() {
        // GIVEN
        given(passwordEncrypter.encrypt(UserConstants.NEW_PASSWORD)).willReturn(UserConstants.ENCODED_NEW_PASSWORD);
        given(tokenStore.getUsername(Tokens.TOKEN)).willReturn(UserConstants.USERNAME);
        given(userRepository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.passwordExpired()));

        // WHEN
        service.changePassword(Tokens.TOKEN, UserConstants.NEW_PASSWORD);

        // THEN
        verify(userRepository).resetPassword(UserConstants.USERNAME, UserConstants.ENCODED_NEW_PASSWORD);
    }

    @Test
    @DisplayName("When changing a password, then the updated data is sent to the repository")
    void testChangePassword_ResetsPassword() {
        // GIVEN
        given(passwordEncrypter.encrypt(UserConstants.NEW_PASSWORD)).willReturn(UserConstants.ENCODED_NEW_PASSWORD);
        given(tokenStore.getUsername(Tokens.TOKEN)).willReturn(UserConstants.USERNAME);
        given(userRepository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.enabled()));

        // WHEN
        service.changePassword(Tokens.TOKEN, UserConstants.NEW_PASSWORD);

        // THEN
        verify(userRepository).resetPassword(UserConstants.USERNAME, UserConstants.ENCODED_NEW_PASSWORD);
    }

    @Test
    @DisplayName("When the token is used, then it is consumed before changing the user")
    void testChangePassword_TokenConsumedBeforeReset() {
        final InOrder order;

        // GIVEN
        given(passwordEncrypter.encrypt(UserConstants.NEW_PASSWORD)).willReturn(UserConstants.ENCODED_PASSWORD);
        given(tokenStore.getUsername(Tokens.TOKEN)).willReturn(UserConstants.USERNAME);
        given(userRepository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.enabled()));

        // WHEN
        service.changePassword(Tokens.TOKEN, UserConstants.NEW_PASSWORD);

        // THEN
        order = inOrder(tokenStore, userRepository);
        order.verify(tokenStore)
            .consumeToken(Tokens.TOKEN);
        order.verify(userRepository)
            .resetPassword(UserConstants.USERNAME, UserConstants.ENCODED_PASSWORD);
    }

}

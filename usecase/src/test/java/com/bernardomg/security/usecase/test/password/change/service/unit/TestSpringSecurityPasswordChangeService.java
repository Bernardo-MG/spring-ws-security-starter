
package com.bernardomg.security.usecase.test.password.change.service.unit;

import static org.mockito.BDDMockito.given;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.security.domain.password.change.exception.InvalidPasswordChangeException;
import com.bernardomg.security.domain.user.exception.DisabledUserException;
import com.bernardomg.security.domain.user.exception.ExpiredUserException;
import com.bernardomg.security.domain.user.exception.LockedUserException;
import com.bernardomg.security.domain.user.exception.MissingUsernameException;
import com.bernardomg.security.domain.user.repository.UserRepository;
import com.bernardomg.security.usecase.password.change.service.DefaultPasswordChangeService;
import com.bernardomg.security.usecase.password.encrypt.PasswordEncrypter;
import com.bernardomg.security.usecase.session.UsernameInSessionProvider;
import com.bernardomg.security.usecase.test.user.config.factory.UserConstants;
import com.bernardomg.security.usecase.test.user.config.factory.Users;
import com.bernardomg.validation.domain.model.FieldFailure;
import com.bernardomg.validation.test.assertion.ValidationAssertions;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultPasswordChangeService - changePasswordForUserInSession")
class TestSpringSecurityPasswordChangeService {

    @Mock
    private PasswordEncrypter            passwordEncrypter;

    @Mock
    private UserRepository               repository;

    @InjectMocks
    private DefaultPasswordChangeService service;

    @Mock
    private UsernameInSessionProvider    usernameInSessionProvider;

    @BeforeEach
    void setUpUsername() {
        Mockito.when(usernameInSessionProvider.getCurrentUsername())
            .thenReturn(Optional.of(UserConstants.USERNAME));
    }

    @Test
    @DisplayName("When changing the password of a disabled user, then the operation fails")
    void testChangePasswordForUserInSession_Disabled() {
        final ThrowingCallable action;
        final Exception        exception;

        // GIVEN
        given(passwordEncrypter.matches(UserConstants.PASSWORD, UserConstants.PASSWORD)).willReturn(true);
        given(repository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.disabled()));
        given(repository.findPassword(UserConstants.USERNAME)).willReturn(Optional.of(UserConstants.PASSWORD));

        // WHEN
        action = () -> service.changePasswordForUserInSession(UserConstants.PASSWORD, UserConstants.NEW_PASSWORD);

        // THEN
        exception = Assertions.catchThrowableOfType(DisabledUserException.class, action);

        Assertions.assertThat(exception.getMessage())
            .as("When changing the password of a disabled user, then the operation fails (exception get message)")
            .isEqualTo("User " + UserConstants.USERNAME + " is disabled");
    }

    @Test
    @DisplayName("When changing the password of an expired user, then the operation fails")
    void testChangePasswordForUserInSession_Expired() {
        final ThrowingCallable action;
        final Exception        exception;

        // GIVEN
        given(passwordEncrypter.matches(UserConstants.PASSWORD, UserConstants.PASSWORD)).willReturn(true);
        given(passwordEncrypter.matches(UserConstants.PASSWORD, UserConstants.PASSWORD)).willReturn(true);
        given(repository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.expired()));
        given(repository.findPassword(UserConstants.USERNAME)).willReturn(Optional.of(UserConstants.PASSWORD));

        // WHEN
        action = () -> service.changePasswordForUserInSession(UserConstants.PASSWORD, UserConstants.NEW_PASSWORD);

        // THEN
        exception = Assertions.catchThrowableOfType(ExpiredUserException.class, action);

        Assertions.assertThat(exception.getMessage())
            .as("When changing the password of an expired user, then the operation fails (exception get message)")
            .isEqualTo("User " + UserConstants.USERNAME + " is expired");
    }

    @Test
    @DisplayName("When changing the password with invalid input, then an exception is thrown")
    void testChangePasswordForUserInSession_InvalidPassword() {
        final ThrowingCallable action;
        final FieldFailure     failure;

        // GIVEN
        given(passwordEncrypter.matches(UserConstants.PASSWORD, UserConstants.PASSWORD)).willReturn(true);
        given(repository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.enabled()));
        given(repository.findPassword(UserConstants.USERNAME)).willReturn(Optional.of(UserConstants.PASSWORD));

        // WHEN
        action = () -> service.changePasswordForUserInSession(UserConstants.PASSWORD, "abc");

        // THEN
        failure = new FieldFailure("tooWeak", "password", "password.tooWeak", "");

        ValidationAssertions.assertThatFieldFails(action, failure);
    }

    @Test
    @DisplayName("When changing the password of a locked user, then the operation fails")
    void testChangePasswordForUserInSession_Locked() {
        final ThrowingCallable action;
        final Exception        exception;

        // GIVEN
        given(passwordEncrypter.matches(UserConstants.PASSWORD, UserConstants.PASSWORD)).willReturn(true);
        given(repository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.locked()));
        given(repository.findPassword(UserConstants.USERNAME)).willReturn(Optional.of(UserConstants.PASSWORD));

        // WHEN
        action = () -> service.changePasswordForUserInSession(UserConstants.PASSWORD, UserConstants.NEW_PASSWORD);

        // THEN
        exception = Assertions.catchThrowableOfType(LockedUserException.class, action);

        Assertions.assertThat(exception.getMessage())
            .as("When changing the password of a locked user, then the operation fails (exception get message)")
            .isEqualTo("User " + UserConstants.USERNAME + " is locked");
    }

    @Test
    @DisplayName("When authentication data is missing, then an exception is thrown")
    void testChangePasswordForUserInSession_MissingAuthentication() {
        final ThrowingCallable action;
        final Exception        exception;

        // GIVEN
        Mockito.when(usernameInSessionProvider.getCurrentUsername())
            .thenReturn(Optional.ofNullable(null));

        // WHEN
        action = () -> service.changePasswordForUserInSession(UserConstants.PASSWORD, UserConstants.NEW_PASSWORD);

        // THEN
        exception = Assertions.catchThrowableOfType(InvalidPasswordChangeException.class, action);

        Assertions.assertThat(exception.getMessage())
            .as("When authentication data is missing, then an exception is thrown (exception get message)")
            .isEqualTo("No user authenticated");
    }

    @Test
    @DisplayName("When the stored password is missing, then the password change is rejected")
    void testChangePasswordForUserInSession_MissingPassword() {
        final ThrowingCallable action;

        // GIVEN
        given(repository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.enabled()));
        given(repository.findPassword(UserConstants.USERNAME)).willReturn(Optional.empty());

        // WHEN
        action = () -> service.changePasswordForUserInSession(UserConstants.PASSWORD, UserConstants.NEW_PASSWORD);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing password prevents the password change")
            .isInstanceOf(InvalidPasswordChangeException.class);
    }

    @Test
    @DisplayName("When changing the password of a nonexistent user, then the operation fails")
    void testChangePasswordForUserInSession_NotExistingUser() {
        final ThrowingCallable action;
        final Exception        exception;

        // GIVEN
        given(repository.findOne(UserConstants.USERNAME)).willReturn(Optional.empty());

        // WHEN
        action = () -> service.changePasswordForUserInSession(UserConstants.PASSWORD, UserConstants.NEW_PASSWORD);

        // THEN
        exception = Assertions.catchThrowableOfType(MissingUsernameException.class, action);

        Assertions.assertThat(exception.getMessage())
            .as("When changing the password of a nonexistent user, then the operation fails (exception get message)")
            .isEqualTo("Missing username username for user");
    }

    @Test
    @DisplayName("When the current password does not match, then an exception is thrown")
    void testChangePasswordForUserInSession_NotMatchingPassword() {
        final ThrowingCallable action;
        final FieldFailure     failure;

        // GIVEN
        given(passwordEncrypter.matches(UserConstants.PASSWORD, UserConstants.PASSWORD)).willReturn(false);
        given(repository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.enabled()));
        given(repository.findPassword(UserConstants.USERNAME)).willReturn(Optional.of(UserConstants.PASSWORD));

        // WHEN
        action = () -> service.changePasswordForUserInSession(UserConstants.PASSWORD, UserConstants.NEW_PASSWORD);

        // THEN
        failure = new FieldFailure("notMatch", "oldPassword", "oldPassword.notMatch", UserConstants.PASSWORD);

        ValidationAssertions.assertThatFieldFails(action, failure);
    }

    @Test
    @DisplayName("When the user does not exist, then an exception is thrown")
    void testChangePasswordForUserInSession_NoUser() {
        final ThrowingCallable action;

        // GIVEN
        given(repository.findOne(UserConstants.USERNAME)).willReturn(Optional.empty());

        // WHEN
        action = () -> service.changePasswordForUserInSession(UserConstants.PASSWORD, UserConstants.NEW_PASSWORD);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("When the user does not exist, then an exception is thrown (action)")
            .isInstanceOf(MissingUsernameException.class);
    }

    @Test
    @DisplayName("When changing the password of a user with an expired password, then the password is reset")
    void testChangePasswordForUserInSession_PasswordExpired() {

        // GIVEN
        given(passwordEncrypter.encrypt(UserConstants.NEW_PASSWORD)).willReturn(UserConstants.ENCODED_NEW_PASSWORD);
        given(passwordEncrypter.matches(UserConstants.PASSWORD, UserConstants.PASSWORD)).willReturn(true);
        given(repository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.passwordExpired()));
        given(repository.findPassword(UserConstants.USERNAME)).willReturn(Optional.of(UserConstants.PASSWORD));

        // WHEN
        service.changePasswordForUserInSession(UserConstants.PASSWORD, UserConstants.NEW_PASSWORD);

        // THEN
        Mockito.verify(repository)
            .resetPassword(UserConstants.USERNAME, UserConstants.ENCODED_NEW_PASSWORD);
    }

    @Test
    @DisplayName("When changing a password successfully, then the password is reset")
    void testChangePasswordForUserInSession_Resets() {

        // GIVEN
        given(passwordEncrypter.encrypt(UserConstants.NEW_PASSWORD)).willReturn(UserConstants.ENCODED_NEW_PASSWORD);
        given(passwordEncrypter.matches(UserConstants.PASSWORD, UserConstants.PASSWORD)).willReturn(true);
        given(repository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.enabled()));
        given(repository.findPassword(UserConstants.USERNAME)).willReturn(Optional.of(UserConstants.PASSWORD));

        // WHEN
        service.changePasswordForUserInSession(UserConstants.PASSWORD, UserConstants.NEW_PASSWORD);

        // THEN
        Mockito.verify(repository)
            .resetPassword(UserConstants.USERNAME, UserConstants.ENCODED_NEW_PASSWORD);
    }

}

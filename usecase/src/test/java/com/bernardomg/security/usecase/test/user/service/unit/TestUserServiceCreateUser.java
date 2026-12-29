
package com.bernardomg.security.usecase.test.user.service.unit;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.event.emitter.EventEmitter;
import com.bernardomg.security.domain.role.exception.MissingRoleException;
import com.bernardomg.security.domain.role.repository.RoleRepository;
import com.bernardomg.security.domain.user.model.User;
import com.bernardomg.security.domain.user.repository.UserRepository;
import com.bernardomg.security.usecase.password.encrypt.PasswordEncrypter;
import com.bernardomg.security.usecase.test.user.config.factory.RoleConstants;
import com.bernardomg.security.usecase.test.user.config.factory.UserConstants;
import com.bernardomg.security.usecase.test.user.config.factory.Users;
import com.bernardomg.security.usecase.token.UserTokenStore;
import com.bernardomg.security.usecase.user.service.DefaultUserService;
import com.bernardomg.validation.domain.model.FieldFailure;
import com.bernardomg.validation.test.assertion.ValidationAssertions;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultUserService - create")
class TestUserServiceCreateUser {

    @Mock
    private EventEmitter       eventEmitter;

    @Mock
    private PasswordEncrypter  passwordEncrypt;

    @Mock
    private RoleRepository     roleRepository;

    @InjectMocks
    private DefaultUserService service;

    @Mock
    private UserTokenStore     tokenStore;

    @Mock
    private UserRepository     userRepository;

    @Test
    @DisplayName("When creating a user with case-insensitive input, then the user is saved to the repository")
    void testCreate_Case_AddsEntity() {
        // GIVEN
        given(passwordEncrypt.encrypt("")).willReturn(UserConstants.ENCODED_PASSWORD);
        given(userRepository.save(Users.newlyCreated(), UserConstants.ENCODED_PASSWORD))
            .willReturn(Users.newlyCreated());

        // WHEN
        service.create(Users.upperCase());

        // THEN
        verify(userRepository).save(Users.newlyCreated(), UserConstants.ENCODED_PASSWORD);
    }

    @Test
    @DisplayName("When creating a user with case-insensitive input, then the created user is returned")
    void testCreate_Case_ReturnedData() {
        final User user;

        // GIVEN
        given(passwordEncrypt.encrypt("")).willReturn(UserConstants.ENCODED_PASSWORD);
        given(userRepository.save(Users.newlyCreated(), UserConstants.ENCODED_PASSWORD))
            .willReturn(Users.newlyCreated());

        // WHEN
        user = service.create(Users.upperCase());

        // THEN
        Assertions.assertThat(user)
            .as("When creating a user with case-insensitive input, then the created user is returned (user)")
            .isEqualTo(Users.newlyCreated());
    }

    @Test
    @DisplayName("When creating a user with a duplicated role, then a validation error is raised")
    void testCreate_DuplicatedRole() {
        final ThrowingCallable action;
        final FieldFailure     failure;

        // GIVEN
        given(roleRepository.exists(RoleConstants.NAME)).willReturn(true);

        // WHEN
        action = () -> service.create(Users.duplicatedRole());

        // THEN
        failure = new FieldFailure("duplicated", "roles[]", "roles[].duplicated", 1L);

        ValidationAssertions.assertThatFieldFails(action, failure);
    }

    @Test
    @DisplayName("When creating a user with an existing email, then a validation error is raised")
    void testCreate_ExistingEmail() {
        final ThrowingCallable action;
        final FieldFailure     failure;

        // GIVEN
        given(userRepository.existsByEmail(UserConstants.EMAIL)).willReturn(true);

        // WHEN
        action = () -> service.create(Users.withoutRoles());

        // THEN
        failure = new FieldFailure("existing", "email", "email.existing", UserConstants.EMAIL);

        ValidationAssertions.assertThatFieldFails(action, failure);
    }

    @Test
    @DisplayName("When creating a user with an existing username, then a validation error is raised")
    void testCreate_ExistingUsername() {
        final ThrowingCallable action;
        final FieldFailure     failure;

        // GIVEN
        given(userRepository.exists(UserConstants.USERNAME)).willReturn(true);

        // WHEN
        action = () -> service.create(Users.withoutRoles());

        // THEN
        failure = new FieldFailure("existing", "username", "username.existing", UserConstants.USERNAME);

        ValidationAssertions.assertThatFieldFails(action, failure);
    }

    @Test
    @DisplayName("When creating a user with an invalid email, then a validation error is raised")
    void testCreate_InvalidEmail() {
        final ThrowingCallable action;
        final FieldFailure     failure;

        // WHEN
        action = () -> service.create(Users.invalidEmail());

        // THEN
        failure = new FieldFailure("invalid", "email", "email.invalid", "abc");

        ValidationAssertions.assertThatFieldFails(action, failure);
    }

    @Test
    @DisplayName("When a user has existing and missing roles, then the missing role is reported")
    void testCreate_MixedRoles_MissingRole() {
        final User                 user;
        final ThrowingCallable     action;
        final MissingRoleException exception;

        // GIVEN
        user = Users.addRole();

        given(roleRepository.exists(RoleConstants.NAME)).willReturn(true);
        given(roleRepository.exists(RoleConstants.ALTERNATIVE_NAME)).willReturn(false);

        // WHEN
        action = () -> service.create(user);
        exception = Assertions.catchThrowableOfType(MissingRoleException.class, action);

        // THEN
        Assertions.assertThat(exception.getName())
            .as("The missing role is identified")
            .isEqualTo(RoleConstants.ALTERNATIVE_NAME);
    }

    @Test
    @DisplayName("When creating a user with a missing role, then a MissingRoleException is thrown")
    void testCreate_NotExistingRole() {
        final ThrowingCallable action;

        // GIVEN
        given(roleRepository.exists(RoleConstants.NAME)).willReturn(false);

        // WHEN
        action = () -> service.create(Users.enabled());

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("When creating a user with a missing role, then a MissingRoleException is thrown (action)")
            .isInstanceOf(MissingRoleException.class);
    }

    @Test
    @DisplayName("When creating a user with padded input, then the user is saved to the repository")
    void testCreate_Padded_AddsEntity() {
        // GIVEN
        given(passwordEncrypt.encrypt("")).willReturn(UserConstants.ENCODED_PASSWORD);
        given(userRepository.save(Users.newlyCreated(), UserConstants.ENCODED_PASSWORD))
            .willReturn(Users.newlyCreated());

        // WHEN
        service.create(Users.padded());

        // THEN
        verify(userRepository).save(Users.newlyCreated(), UserConstants.ENCODED_PASSWORD);
    }

    @Test
    @DisplayName("When creating a user with padded input, then the created user is returned")
    void testCreate_Padded_ReturnedData() {
        final User user;

        // GIVEN
        given(passwordEncrypt.encrypt("")).willReturn(UserConstants.ENCODED_PASSWORD);
        given(userRepository.save(Users.newlyCreated(), UserConstants.ENCODED_PASSWORD))
            .willReturn(Users.newlyCreated());

        // WHEN
        user = service.create(Users.padded());

        // THEN
        Assertions.assertThat(user)
            .as("When creating a user with padded input, then the created user is returned (user)")
            .isEqualTo(Users.newlyCreated());
    }

    @Test
    @DisplayName("When creating a user with roles, then the user is saved to the repository")
    void testCreate_Role_PersistedData() {
        // GIVEN
        given(passwordEncrypt.encrypt("")).willReturn(UserConstants.ENCODED_PASSWORD);
        given(roleRepository.exists(RoleConstants.NAME)).willReturn(true);
        given(userRepository.save(Users.newlyCreatedWithRole(), UserConstants.ENCODED_PASSWORD))
            .willReturn(Users.newlyCreated());

        // WHEN
        service.create(Users.withRole());

        // THEN
        verify(userRepository).save(Users.newlyCreatedWithRole(), UserConstants.ENCODED_PASSWORD);
    }

    @Test
    @DisplayName("When creating a user with roles, then the created user is returned")
    void testCreate_Role_ReturnedData() {
        final User user;

        // GIVEN
        given(passwordEncrypt.encrypt("")).willReturn(UserConstants.ENCODED_PASSWORD);
        given(roleRepository.exists(RoleConstants.NAME)).willReturn(true);
        given(userRepository.save(Users.newlyCreatedWithRole(), UserConstants.ENCODED_PASSWORD))
            .willReturn(Users.newlyCreatedWithRole());

        // WHEN
        user = service.create(Users.withRole());

        // THEN
        Assertions.assertThat(user)
            .as("When creating a user with roles, then the created user is returned (user)")
            .isEqualTo(Users.newlyCreatedWithRole());
    }

    @Test
    @DisplayName("When creating a user without roles, then the user is saved to the repository")
    void testCreate_WithoutRoles_PersistedData() {
        // GIVEN
        given(passwordEncrypt.encrypt("")).willReturn(UserConstants.ENCODED_PASSWORD);
        given(userRepository.save(Users.newlyCreated(), UserConstants.ENCODED_PASSWORD))
            .willReturn(Users.newlyCreatedWithRole());

        // WHEN
        service.create(Users.withoutRoles());

        // THEN
        verify(userRepository).save(Users.newlyCreated(), UserConstants.ENCODED_PASSWORD);
    }

    @Test
    @DisplayName("When creating a user without roles, then the created user is returned")
    void testCreate_WithoutRoles_ReturnedData() {
        final User user;

        // GIVEN
        given(passwordEncrypt.encrypt("")).willReturn(UserConstants.ENCODED_PASSWORD);
        given(userRepository.save(Users.newlyCreated(), UserConstants.ENCODED_PASSWORD))
            .willReturn(Users.newlyCreated());

        // WHEN
        user = service.create(Users.withoutRoles());

        // THEN
        Assertions.assertThat(user)
            .as("When creating a user without roles, then the created user is returned (user)")
            .isEqualTo(Users.newlyCreated());
    }

}

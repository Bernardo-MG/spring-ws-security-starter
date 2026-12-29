
package com.bernardomg.security.usecase.test.user.service.unit;

import static org.mockito.BDDMockito.given;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.security.domain.role.repository.RoleRepository;
import com.bernardomg.security.domain.user.exception.MissingUsernameException;
import com.bernardomg.security.domain.user.model.User;
import com.bernardomg.security.domain.user.repository.UserRepository;
import com.bernardomg.security.usecase.password.encrypt.PasswordEncrypter;
import com.bernardomg.security.usecase.test.user.config.factory.UserConstants;
import com.bernardomg.security.usecase.test.user.config.factory.Users;
import com.bernardomg.security.usecase.user.service.DefaultUserService;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultUserService - getOne")
class TestUserServiceGetOne {

    @Mock
    private PasswordEncrypter  passwordEncrypter;

    @Mock
    private RoleRepository     roleRepository;

    @InjectMocks
    private DefaultUserService service;

    @Mock
    private UserRepository     userRepository;

    @Test
    @DisplayName("When the user exists, then it is returned")
    void testGetOne() {
        final User user;

        // GIVEN
        given(userRepository.findOne(UserConstants.USERNAME)).willReturn(Optional.of(Users.enabled()));

        // WHEN
        user = service.getOne(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(user)
            .as("The existing user is returned")
            .usingRecursiveComparison()
            .isEqualTo(Users.enabled());
    }

    @Test
    @DisplayName("When the user does not exist, then an exception is thrown")
    void testGetOne_NoData() {
        final ThrowingCallable action;

        // GIVEN
        given(userRepository.findOne(UserConstants.USERNAME)).willReturn(Optional.empty());

        // WHEN
        action = () -> service.getOne(UserConstants.USERNAME);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing user is reported")
            .isInstanceOf(MissingUsernameException.class);
    }

}

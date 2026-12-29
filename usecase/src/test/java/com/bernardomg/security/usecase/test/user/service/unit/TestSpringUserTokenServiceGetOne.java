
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

import com.bernardomg.security.domain.user.exception.MissingUserTokenException;
import com.bernardomg.security.domain.user.model.UserToken;
import com.bernardomg.security.domain.user.repository.UserTokenRepository;
import com.bernardomg.security.usecase.test.user.config.factory.UserTokenConstants;
import com.bernardomg.security.usecase.test.user.config.factory.UserTokens;
import com.bernardomg.security.usecase.user.service.SpringUserTokenService;

@ExtendWith(MockitoExtension.class)
@DisplayName("SpringUserTokenService - getOne")
class TestSpringUserTokenServiceGetOne {

    @InjectMocks
    private SpringUserTokenService service;

    @Mock
    private UserTokenRepository    userTokenRepository;

    @Test
    @DisplayName("When the user token exists, then it is returned")
    void testGetOne() {
        final UserToken userToken;

        // GIVEN
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.of(UserTokens.valid()));

        // WHEN
        userToken = service.getOne(UserTokenConstants.TOKEN);

        // THEN
        Assertions.assertThat(userToken)
            .as("The existing user token is returned")
            .usingRecursiveComparison()
            .isEqualTo(UserTokens.valid());
    }

    @Test
    @DisplayName("When the user token does not exist, then an exception is thrown")
    void testGetOne_NoData() {
        final ThrowingCallable action;

        // GIVEN
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.empty());

        // WHEN
        action = () -> service.getOne(UserTokenConstants.TOKEN);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing user token is reported")
            .isInstanceOf(MissingUserTokenException.class);
    }

}

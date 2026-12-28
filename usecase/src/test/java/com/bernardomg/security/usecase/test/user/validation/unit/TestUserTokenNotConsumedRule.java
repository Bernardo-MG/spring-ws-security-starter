
package com.bernardomg.security.usecase.test.user.validation.unit;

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
import com.bernardomg.security.usecase.test.user.config.factory.UserTokens;
import com.bernardomg.security.usecase.user.validation.UserTokenNotConsumedRule;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserTokenNotConsumedRule - check")
class TestUserTokenNotConsumedRule {

    @InjectMocks
    private UserTokenNotConsumedRule rule;

    @Mock
    private UserTokenRepository      userTokenRepository;

    @Test
    @DisplayName("When the token does not exist, then an exception is thrown")
    void testCheck_MissingToken() {
        final ThrowingCallable action;
        final UserToken        token;

        // GIVEN
        token = UserTokens.valid();
        given(userTokenRepository.findOne(token.token())).willReturn(Optional.empty());

        // WHEN
        action = () -> rule.check(token);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing user token is reported")
            .isInstanceOf(MissingUserTokenException.class);
    }

}


package com.bernardomg.security.usecase.test.user.validation.unit;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.bernardomg.security.domain.user.model.UserToken;
import com.bernardomg.security.usecase.test.user.config.factory.UserTokens;
import com.bernardomg.security.usecase.user.validation.UserTokenNotConsumedRule;
import com.bernardomg.validation.domain.model.FieldFailure;

@DisplayName("UserTokenNotConsumedRule - check")
class TestUserTokenNotConsumedRule {

    private final UserTokenNotConsumedRule rule = new UserTokenNotConsumedRule();

    @Test
    @DisplayName("When the token is consumed, then validation fails")
    void testCheck_Consumed() {
        final Optional<FieldFailure> failure;
        final UserToken              token;

        // GIVEN
        token = UserTokens.consumed();

        // WHEN
        failure = rule.check(token);

        // THEN
        Assertions.assertThat(failure)
            .as("The consumed token is rejected")
            .isPresent();
    }

    @Test
    @DisplayName("When the token is not consumed, then validation succeeds")
    void testCheck_Valid() {
        final Optional<FieldFailure> failure;
        final UserToken              token;

        // GIVEN
        token = UserTokens.valid();

        // WHEN
        failure = rule.check(token);

        // THEN
        Assertions.assertThat(failure)
            .as("The token is not consumed")
            .isEmpty();
    }

}

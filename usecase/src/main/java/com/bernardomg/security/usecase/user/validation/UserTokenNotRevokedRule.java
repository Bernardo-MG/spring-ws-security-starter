
package com.bernardomg.security.usecase.user.validation;

import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bernardomg.security.domain.user.exception.MissingUserTokenException;
import com.bernardomg.security.domain.user.model.UserToken;
import com.bernardomg.security.domain.user.repository.UserTokenRepository;
import com.bernardomg.validation.domain.model.FieldFailure;
import com.bernardomg.validation.validator.FieldRule;

/**
 * Checks the user token is not revoked.
 */
public final class UserTokenNotRevokedRule implements FieldRule<UserToken> {

    /**
     * Logger for the class.
     */
    private static final Logger       log = LoggerFactory.getLogger(UserTokenNotRevokedRule.class);

    private final UserTokenRepository userTokenRepository;

    public UserTokenNotRevokedRule(final UserTokenRepository userTokenRepo) {
        super();

        userTokenRepository = Objects.requireNonNull(userTokenRepo);
    }

    @Override
    public final Optional<FieldFailure> check(final UserToken token) {
        final Optional<FieldFailure> failure;
        final FieldFailure           fieldFailure;
        final UserToken              existing;

        existing = userTokenRepository.findOne(token.token())
            .orElseThrow(() -> {
                log.error("Missing token");
                return new MissingUserTokenException(token.token());
            });
        if (existing.revoked()) {
            log.error("Editing revoked token");
            fieldFailure = new FieldFailure("invalidValue", "revoked", existing.revoked());
            failure = Optional.of(fieldFailure);
        } else {
            failure = Optional.empty();
        }

        return failure;
    }

}

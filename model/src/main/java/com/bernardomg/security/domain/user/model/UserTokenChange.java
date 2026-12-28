
package com.bernardomg.security.domain.user.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Changes which can be applied to an existing user token. Null values leave the corresponding field unchanged.
 */
public record UserTokenChange(String token, Instant expirationDate, Boolean revoked) {

    public UserTokenChange(final String token, final Instant expirationDate, final Boolean revoked) {
        this.token = Objects.requireNonNull(token, "Token can't be null")
            .trim();
        this.expirationDate = expirationDate;
        this.revoked = revoked;
    }

}

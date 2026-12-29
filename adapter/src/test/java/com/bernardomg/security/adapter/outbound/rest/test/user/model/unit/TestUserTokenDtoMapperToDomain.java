
package com.bernardomg.security.adapter.outbound.rest.test.user.model.unit;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.bernardomg.security.adapter.outbound.rest.user.dto.UserTokenChangeDto;
import com.bernardomg.security.adapter.outbound.rest.user.model.UserTokenDtoMapper;
import com.bernardomg.security.adapter.test.config.jwt.factory.Tokens;
import com.bernardomg.security.domain.user.model.UserTokenChange;

@DisplayName("UserTokenDtoMapper - toDomain")
class TestUserTokenDtoMapperToDomain {

    @Test
    @DisplayName("When only an expiration date is supplied, then the omitted revocation flag is retained as null")
    void testToDomain_Expiration() {
        final UserTokenChangeDto data;
        final UserTokenChange    change;

        // GIVEN
        data = new UserTokenChangeDto().expirationDate(Tokens.EXPIRATION);

        // WHEN
        change = UserTokenDtoMapper.toDomain(data, Tokens.TOKEN);

        // THEN
        Assertions.assertThat(change)
            .as("The partial expiration request is mapped")
            .usingRecursiveComparison()
            .isEqualTo(new UserTokenChange(Tokens.TOKEN, Tokens.EXPIRATION, null));
    }

    @Test
    @DisplayName("When only revocation is supplied, then the omitted expiration date is retained as null")
    void testToDomain_Revoked() {
        final UserTokenChangeDto data;
        final UserTokenChange    change;

        // GIVEN
        data = new UserTokenChangeDto().revoked(true);

        // WHEN
        change = UserTokenDtoMapper.toDomain(data, Tokens.TOKEN);

        // THEN
        Assertions.assertThat(change)
            .as("The partial revocation request is mapped")
            .usingRecursiveComparison()
            .isEqualTo(new UserTokenChange(Tokens.TOKEN, null, true));
    }

}

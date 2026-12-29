
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.account;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.test.config.account.factory.Accounts;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.user.annotation.EnabledUserWithRole;
import com.bernardomg.security.adapter.test.config.user.annotation.EnabledUserWithoutRole;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;
import com.bernardomg.security.domain.account.model.Account;
import com.bernardomg.security.domain.account.repository.AccountRepository;

@IntegrationTest
@DisplayName("JpaUserAccountRepository - findOne")
class ITAccountRepositoryFindOne {

    @Autowired
    private AccountRepository repository;

    @Test
    @DisplayName("When there is no data, then nothing is returned")
    void testFindOne_Empty() {
        final Optional<Account> account;

        // WHEN
        account = repository.findOne(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(account)
            .as("account")
            .isEmpty();
    }

    @Test
    @DisplayName("When the user has no role, then the account is returned")
    @EnabledUserWithoutRole
    void testFindOne_NoRole() {
        final Optional<Account> account;

        // WHEN
        account = repository.findOne(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(account)
            .as("account")
            .contains(Accounts.valid());
    }

    @Test
    @DisplayName("When the user has a role and permissions, then the account is returned")
    @EnabledUserWithRole
    void testFindOne_RoleAndPermissions() {
        final Optional<Account> account;

        // WHEN
        account = repository.findOne(UserConstants.USERNAME);

        // THEN
        Assertions.assertThat(account)
            .as("account")
            .contains(Accounts.valid());
    }

}

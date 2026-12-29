
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.account;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.repository.user.UserSpringRepository;
import com.bernardomg.security.adapter.test.config.account.factory.Accounts;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.user.annotation.OnlyUser;
import com.bernardomg.security.domain.account.model.Account;
import com.bernardomg.security.domain.account.repository.AccountRepository;

@IntegrationTest
@DisplayName("JpaUserAccountRepository - save")
class ITAccountRepositorySaveAudit {

    @Autowired
    private AccountRepository    repository;

    @Autowired
    private UserSpringRepository springRepository;

    @Test
    @DisplayName("When the account name changes, then the update timestamp is recorded")
    @OnlyUser
    void testSave_NameChange_UpdatedAt() {
        final Account account;

        // GIVEN
        account = Accounts.nameChange();

        // WHEN
        repository.save(account);

        // THEN
        Assertions.assertThat(springRepository.findAll())
            .as("The account's user has an update timestamp")
            .singleElement()
            .extracting(entity -> entity.getAudit()
                .getUpdatedAt())
            .isNotNull();
    }

}

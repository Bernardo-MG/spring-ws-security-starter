
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.account;

import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.model.user.UserEntity;
import com.bernardomg.security.adapter.inbound.jpa.repository.user.UserSpringRepository;
import com.bernardomg.security.adapter.test.config.account.factory.Accounts;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.user.annotation.EnabledUserWithRole;
import com.bernardomg.security.adapter.test.config.user.annotation.EnabledUserWithoutRole;
import com.bernardomg.security.adapter.test.config.user.factory.UserEntities;
import com.bernardomg.security.domain.account.exception.MissingAccountException;
import com.bernardomg.security.domain.account.model.Account;
import com.bernardomg.security.domain.account.repository.AccountRepository;

@IntegrationTest
@DisplayName("JpaUserAccountRepository - save")
class ITAccountRepositorySave {

    @Autowired
    private AccountRepository    repository;

    @Autowired
    private UserSpringRepository userSpringRepository;

    @Test
    @DisplayName("When saving an account for a nonexistent user, then an exception is thrown")
    void testSave_MissingAccount() {
        final Account          account;
        final ThrowingCallable action;

        // GIVEN
        account = Accounts.nameChange();

        // WHEN
        action = () -> repository.save(account);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The missing account is reported")
            .isInstanceOf(MissingAccountException.class);
    }

    @Test
    @DisplayName("When saving an account for a nonexistent user, then nothing is persisted")
    void testSave_MissingAccount_NotPersisted() {
        final Account account;

        // GIVEN
        account = Accounts.nameChange();

        // WHEN
        Assertions.catchThrowable(() -> repository.save(account));

        // THEN
        Assertions.assertThat(userSpringRepository.findAll())
            .as("No user is persisted")
            .isEmpty();
    }

    @Test
    @DisplayName("When changing the name, then the data is persisted")
    @EnabledUserWithoutRole
    void testSave_NameChange_PersistedData() {
        final List<UserEntity> users;
        final Account          account;

        // GIVEN
        account = Accounts.nameChange();

        // WHEN
        repository.save(account);

        // THEN
        users = userSpringRepository.findAll();

        Assertions.assertThat(users)
            .as("The account name is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id", "roles.permissions.id", "audit")
            .isEqualTo(UserEntities.nameChange());
    }

    @Test
    @DisplayName("When changing the name, then the data is returned")
    @EnabledUserWithRole
    void testSave_NameChange_ReturnedData() {
        final Account saved;
        final Account account;

        // GIVEN
        account = Accounts.nameChange();

        // WHEN
        saved = repository.save(account);

        // THEN
        Assertions.assertThat(saved)
            .as("The updated account is returned")
            .isEqualTo(Accounts.nameChange());
    }

}


package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.login;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.login.annotation.LinkedLoginRegister;
import com.bernardomg.security.adapter.test.config.login.annotation.LoggedInLoginRegister;
import com.bernardomg.security.adapter.test.config.login.factory.LoginRegisters;
import com.bernardomg.security.adapter.test.config.user.annotation.EnabledUserWithoutRole;
import com.bernardomg.security.domain.login.model.LoginRegister;
import com.bernardomg.security.domain.login.repository.LoginRegisterRepository;

@IntegrationTest
@DisplayName("JpaLoginRegisterRepository - findAll")
class ITLoginRegisterRepositoryFindAll {

    @Autowired
    private LoginRegisterRepository repository;

    @Test
    @DisplayName("When all login registers are requested, then all data is returned")
    @LoggedInLoginRegister
    void testFindAll() {
        final Page<LoginRegister> logins;
        final Pagination          pagination;
        final Sorting             sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        // WHEN
        logins = repository.findAll(pagination, sorting);

        // THEN
        Assertions.assertThat(logins)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("logins")
            .singleElement()
            .isEqualTo(LoginRegisters.loggedIn());
    }

    @Test
    @DisplayName("When a login register is linked to a user, then the user's username is returned")
    @EnabledUserWithoutRole
    @LinkedLoginRegister
    void testFindAll_LinkedUser_UsernameFromUser() {
        final Page<LoginRegister> logins;
        final Pagination          pagination;
        final Sorting             sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        // WHEN
        logins = repository.findAll(pagination, sorting);

        // THEN
        Assertions.assertThat(logins)
            .as("When a login register is linked to a user, then the user's username is returned (logins)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .singleElement()
            .isEqualTo(LoginRegisters.loggedIn());
    }

    @Test
    @DisplayName("When there is no data, then nothing is returned")
    void testFindAll_NoData() {
        final Page<LoginRegister> logins;
        final Pagination          pagination;
        final Sorting             sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        // WHEN
        logins = repository.findAll(pagination, sorting);

        // THEN
        Assertions.assertThat(logins)
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .as("logins")
            .isEmpty();
    }

}

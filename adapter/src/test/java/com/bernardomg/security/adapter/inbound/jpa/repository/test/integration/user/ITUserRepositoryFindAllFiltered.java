
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.user;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.user.annotation.OnlyUser;
import com.bernardomg.security.adapter.test.config.user.factory.UserFilters;
import com.bernardomg.security.domain.user.filter.UserFilter;
import com.bernardomg.security.domain.user.model.User;
import com.bernardomg.security.domain.user.repository.UserRepository;

@IntegrationTest
@DisplayName("JpaUserRepository - findAll")
class ITUserRepositoryFindAllFiltered {

    @Autowired
    private UserRepository repository;

    @Test
    @DisplayName("When filtering by name, then matching users are returned")
    @OnlyUser
    void testFindAll_Name() {
        final Page<User> result;
        final UserFilter sample;
        final Pagination pagination;
        final Sorting    sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        sample = UserFilters.name();

        // WHEN
        result = repository.findAll(sample, pagination, sorting);

        // THEN
        Assertions.assertThat(result)
            .as("When filtering by name, then matching users are returned (result)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .singleElement();
    }

    @Test
    @DisplayName("When filtering by an invalid name, then no users are returned")
    @OnlyUser
    void testFindAll_NameNotExisting() {
        final Page<User> result;
        final UserFilter sample;
        final Pagination pagination;
        final Sorting    sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        sample = UserFilters.invalidName();

        // WHEN
        result = repository.findAll(sample, pagination, sorting);

        // THEN
        Assertions.assertThat(result)
            .as("When filtering by an invalid name, then no users are returned (result)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .isEmpty();
    }

    @Test
    @DisplayName("When filtering by username, then matching users are returned")
    @OnlyUser
    void testFindAll_Username() {
        final Page<User> result;
        final UserFilter sample;
        final Pagination pagination;
        final Sorting    sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        sample = UserFilters.username();

        // WHEN
        result = repository.findAll(sample, pagination, sorting);

        // THEN
        Assertions.assertThat(result)
            .as("When filtering by username, then matching users are returned (result)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .singleElement();
    }

    @Test
    @DisplayName("When filtering by an invalid username, then no users are returned")
    @OnlyUser
    void testFindAll_UsernameNotExisting() {
        final Page<User> result;
        final UserFilter sample;
        final Pagination pagination;
        final Sorting    sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        sample = UserFilters.invalidUsername();

        // WHEN
        result = repository.findAll(sample, pagination, sorting);

        // THEN
        Assertions.assertThat(result)
            .as("When filtering by an invalid username, then no users are returned (result)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .isEmpty();
    }

}

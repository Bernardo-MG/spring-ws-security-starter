
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.role;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.role.annotation.RoleWithoutPermissions;
import com.bernardomg.security.adapter.test.config.role.factory.RoleFilters;
import com.bernardomg.security.adapter.test.config.role.factory.Roles;
import com.bernardomg.security.domain.role.filter.RoleFilter;
import com.bernardomg.security.domain.role.model.Role;
import com.bernardomg.security.domain.role.repository.RoleRepository;

@IntegrationTest
@DisplayName("RoleRepository - find all - filter")
class ITRoleRepositoryFindAllFilter {

    @Autowired
    private RoleRepository repository;

    @Test
    @DisplayName("When filtering by name, then the matching role is returned")
    @RoleWithoutPermissions
    void testFindAll_FilterByName() {
        final Page<Role> roles;
        final RoleFilter sample;
        final Pagination pagination;
        final Sorting    sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        sample = RoleFilters.byName();

        // WHEN
        roles = repository.findAll(sample, pagination, sorting);

        // THEN
        Assertions.assertThat(roles)
            .as("When filtering by name, then the matching role is returned (roles)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Roles.withoutPermissions());
    }

    @Test
    @DisplayName("When filtering by a nonexistent name, then nothing is returned")
    @RoleWithoutPermissions
    void testFindAll_FilterByName_NotExisting() {
        final Page<Role> roles;
        final RoleFilter sample;
        final Pagination pagination;
        final Sorting    sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        sample = RoleFilters.byNameNotExisting();

        // WHEN
        roles = repository.findAll(sample, pagination, sorting);

        // THEN
        Assertions.assertThat(roles)
            .as("When filtering by a nonexistent name, then nothing is returned (roles)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .isEmpty();
    }

    @Test
    @DisplayName("When filtering by name with no data, then nothing is returned")
    void testFindAll_NoData() {
        final Page<Role> roles;
        final RoleFilter sample;
        final Pagination pagination;
        final Sorting    sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        sample = RoleFilters.byName();

        // WHEN
        roles = repository.findAll(sample, pagination, sorting);

        // THEN
        Assertions.assertThat(roles)
            .as("When filtering by name with no data, then nothing is returned (roles)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .isEmpty();
    }

}

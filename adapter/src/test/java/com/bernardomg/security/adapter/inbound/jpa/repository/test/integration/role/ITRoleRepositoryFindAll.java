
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
import com.bernardomg.security.adapter.test.config.role.annotation.RoleWithCrudPermissions;
import com.bernardomg.security.adapter.test.config.role.annotation.RoleWithPermission;
import com.bernardomg.security.adapter.test.config.role.annotation.RoleWithoutPermissions;
import com.bernardomg.security.adapter.test.config.role.factory.RoleFilters;
import com.bernardomg.security.adapter.test.config.role.factory.Roles;
import com.bernardomg.security.domain.role.filter.RoleFilter;
import com.bernardomg.security.domain.role.model.Role;
import com.bernardomg.security.domain.role.repository.RoleRepository;

@IntegrationTest
@DisplayName("JpaRoleRepository - findAll")
class ITRoleRepositoryFindAll {

    @Autowired
    private RoleRepository repository;

    @Test
    @DisplayName("When roles exist, then they are returned")
    @RoleWithoutPermissions
    void testFindAll() {
        final Page<Role> roles;
        final RoleFilter sample;
        final Pagination pagination;
        final Sorting    sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        sample = RoleFilters.empty();

        // WHEN
        roles = repository.findAll(sample, pagination, sorting);

        // THEN
        Assertions.assertThat(roles)
            .as("When roles exist, then they are returned (roles)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Roles.withoutPermissions());
    }

    @Test
    @DisplayName("When no roles exist, then nothing is returned")
    void testFindAll_NoData() {
        final Page<Role> roles;
        final RoleFilter sample;
        final Pagination pagination;
        final Sorting    sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        sample = RoleFilters.empty();

        // WHEN
        roles = repository.findAll(sample, pagination, sorting);

        // THEN
        Assertions.assertThat(roles)
            .as("When no roles exist, then nothing is returned (roles)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .isEmpty();
    }

    @Test
    @DisplayName("When roles have permissions, then they are returned")
    @RoleWithCrudPermissions
    void testFindAll_WithPermissions() {
        final Page<Role> roles;
        final RoleFilter sample;
        final Pagination pagination;
        final Sorting    sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        sample = RoleFilters.empty();

        // WHEN
        roles = repository.findAll(sample, pagination, sorting);

        // THEN
        Assertions.assertThat(roles)
            .as("When roles have permissions, then they are returned (roles)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Roles.withPermissions());
    }

    @Test
    @DisplayName("When roles have a single permission, then they are returned")
    @RoleWithPermission
    void testFindAll_WithSinglePermission() {
        final Page<Role> roles;
        final RoleFilter sample;
        final Pagination pagination;
        final Sorting    sorting;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        sample = RoleFilters.empty();

        // WHEN
        roles = repository.findAll(sample, pagination, sorting);

        // THEN
        Assertions.assertThat(roles)
            .as("When roles have a single permission, then they are returned (roles)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("audit")
            .isEqualTo(Roles.withSinglePermission());
    }

}

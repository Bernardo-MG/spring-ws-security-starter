
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.permission;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.security.adapter.inbound.jpa.repository.test.config.pagination.PaginationTestSupport;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.permission.annotation.SinglePermission;
import com.bernardomg.security.adapter.test.config.permission.factory.ResourcePermissions;
import com.bernardomg.security.domain.permission.model.ResourcePermission;
import com.bernardomg.security.domain.permission.repository.ResourcePermissionRepository;

@DisplayName("JpaResourcePermissionRepository - findAll")
@IntegrationTest
@SinglePermission
class ITResourcePermissionRepositoryFindAllPagination extends PaginationTestSupport<ResourcePermission> {

    @Autowired
    private ResourcePermissionRepository repository;

    ITResourcePermissionRepositoryFindAllPagination() {
        super(1);
    }

    @Override
    protected final Page<ResourcePermission> read(final Pagination pagination) {
        final Sorting sorting;

        sorting = Sorting.unsorted();
        return repository.findAll(pagination, sorting);
    }

    @Test
    @DisplayName("When the first page is requested, then its data is returned")
    void testFindAll_Page1_Data() {
        final Page<ResourcePermission> permissions;
        final Pagination               pagination;

        // GIVEN
        pagination = new Pagination(1, 1);

        // WHEN
        permissions = read(pagination);

        // THEN
        assertPageContents(permissions, ResourcePermissions.create());
    }

    @Test
    @DisplayName("When the second page is requested, then no data is returned")
    void testFindAll_Page2_Data() {
        final Page<ResourcePermission> permissions;
        final Pagination               pagination;
        final Sorting                  sorting;

        // GIVEN
        pagination = new Pagination(2, 1);
        sorting = Sorting.unsorted();

        // WHEN
        permissions = repository.findAll(pagination, sorting);

        // THEN
        Assertions.assertThat(permissions)
            .as("The second page is empty")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .isEmpty();
    }

    @Test
    @DisplayName("When a page is returned, then its metadata matches the request and result")
    void testFindAll_PageMetadata() {
        final Page<ResourcePermission> permissions;
        final Pagination               pagination;

        // GIVEN
        pagination = new Pagination(1, 1);

        // WHEN
        permissions = read(pagination);

        // THEN
        assertPageMetadata(permissions, 1);
    }

    @Test
    @DisplayName("When a page size is requested, then the response contains that many records")
    void testFindAll_PageSize() {
        final Page<ResourcePermission> permissions;
        final Pagination               pagination;

        // GIVEN
        pagination = new Pagination(1, 1);

        // WHEN
        permissions = read(pagination);

        // THEN
        assertPageSize(permissions);
    }

}

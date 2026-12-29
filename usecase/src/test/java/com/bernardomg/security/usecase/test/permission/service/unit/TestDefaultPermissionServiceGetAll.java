
package com.bernardomg.security.usecase.test.permission.service.unit;

import static org.mockito.BDDMockito.given;

import java.util.List;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.security.domain.permission.model.ResourcePermission;
import com.bernardomg.security.domain.permission.repository.ResourcePermissionRepository;
import com.bernardomg.security.usecase.permission.service.DefaultPermissionService;
import com.bernardomg.security.usecase.test.permission.config.factory.ResourcePermissions;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultPermissionService - getAll")
class TestDefaultPermissionServiceGetAll {

    @Mock
    private ResourcePermissionRepository resourcePermissionRepository;

    @InjectMocks
    private DefaultPermissionService     service;

    @Test
    @DisplayName("When permissions exist, then they are returned")
    void testGetAll() {
        final Page<ResourcePermission> read;
        final Pagination               pagination;
        final Sorting                  sorting;
        final Page<ResourcePermission> existing;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        existing = new Page<>(List.of(ResourcePermissions.read()), 0, 0, 0, 0, 0, false, false, sorting);
        given(resourcePermissionRepository.findAll(pagination, sorting)).willReturn(existing);

        // WHEN
        read = service.getAll(pagination, sorting);

        // THEN
        Assertions.assertThat(read)
            .as("When permissions exist, then they are returned (read)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .singleElement()
            .isEqualTo(ResourcePermissions.read());
    }

    @Test
    @DisplayName("When no permissions exist, then nothing is returned")
    void testGetAll_NoData() {
        final Page<ResourcePermission> read;
        final Pagination               pagination;
        final Sorting                  sorting;
        final Page<ResourcePermission> existing;

        // GIVEN
        pagination = new Pagination(1, 10);
        sorting = Sorting.unsorted();

        existing = new Page<>(List.of(), 0, 0, 0, 0, 0, false, false, sorting);
        given(resourcePermissionRepository.findAll(pagination, sorting)).willReturn(existing);

        // WHEN
        read = service.getAll(pagination, sorting);

        // THEN
        Assertions.assertThat(read)
            .as("When no permissions exist, then nothing is returned (read)")
            .extracting(Page::content)
            .asInstanceOf(InstanceOfAssertFactories.LIST)
            .isEmpty();
    }

}

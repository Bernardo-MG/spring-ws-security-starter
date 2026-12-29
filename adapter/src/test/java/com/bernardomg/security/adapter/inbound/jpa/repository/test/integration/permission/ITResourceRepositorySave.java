
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.permission;

import java.util.Collection;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.model.permission.ResourceEntity;
import com.bernardomg.security.adapter.inbound.jpa.repository.permission.ResourceSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.permission.annotation.DataResource;
import com.bernardomg.security.adapter.test.config.permission.factory.PermissionConstants;
import com.bernardomg.security.adapter.test.config.permission.factory.ResourceEntities;
import com.bernardomg.security.adapter.test.config.permission.factory.Resources;
import com.bernardomg.security.domain.permission.model.Resource;
import com.bernardomg.security.domain.permission.repository.ResourceRepository;

@IntegrationTest
@DisplayName("JpaResourceRepository - saveAll")
class ITResourceRepositorySave {

    @Autowired
    private ResourceRepository       repository;

    @Autowired
    private ResourceSpringRepository resourceSpringRepository;

    @Test
    @DisplayName("When a new resource is supplied twice, then it is persisted once")
    void testSaveAll_Duplicate_Persisted() {
        final Resource resource;

        // GIVEN
        resource = Resources.data();

        // WHEN
        repository.saveAll(List.of(resource, resource));

        // THEN
        Assertions.assertThat(resourceSpringRepository.findAll())
            .as("Only one resource is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(ResourceEntities.data());
    }

    @Test
    @DisplayName("When a new resource is supplied twice, then it is returned once")
    void testSaveAll_Duplicate_Returned() {
        final Collection<Resource> created;
        final Resource             resource;

        // GIVEN
        resource = Resources.data();

        // WHEN
        created = repository.saveAll(List.of(resource, resource));

        // THEN
        Assertions.assertThat(created)
            .as("Only one resource is returned")
            .singleElement()
            .isEqualTo(Resources.data());
    }

    @Test
    @DisplayName("When no data is saved, then nothing is persisted")
    void testSaveAll_Empty() {
        final Iterable<ResourceEntity> resources;

        // WHEN
        repository.saveAll(List.of());

        // THEN
        resources = resourceSpringRepository.findAll();

        Assertions.assertThat(resources)
            .as("No resources are persisted")
            .isEmpty();
    }

    @Test
    @DisplayName("When saving an existing resource, then the data is persisted")
    @DataResource
    void testSaveAll_Existing_Persisted() {
        final Iterable<ResourceEntity> resources;
        final Resource                 resource;

        // GIVEN
        resource = Resources.data();

        // WHEN
        repository.saveAll(List.of(resource));

        // THEN
        resources = resourceSpringRepository.findAll();

        Assertions.assertThat(resources)
            .as("The resource is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(ResourceEntities.data());
    }

    @Test
    @DisplayName("When saving an existing resource, then its identity is preserved")
    @DataResource
    void testSaveAll_Existing_RetainsIdentity() {
        final Resource resource;
        final Long     id;

        // GIVEN
        resource = Resources.data();
        id = resourceSpringRepository.findAll()
            .getFirst()
            .getId();

        // WHEN
        repository.saveAll(List.of(resource));

        // THEN
        Assertions.assertThat(resourceSpringRepository.findAll())
            .as("The original resource identity is preserved")
            .singleElement()
            .extracting(ResourceEntity::getId)
            .isEqualTo(id);
    }

    @Test
    @DisplayName("When saving an existing and a new resource, then both are persisted")
    @DataResource
    void testSaveAll_ExistingAndNew_Persisted() {
        final Resource existing;
        final Resource created;

        // GIVEN
        existing = Resources.data();
        created = new Resource(PermissionConstants.DATA_2);

        // WHEN
        repository.saveAll(List.of(existing, created));

        // THEN
        Assertions.assertThat(resourceSpringRepository.findAll())
            .as("The existing and new resource names are persisted")
            .extracting(ResourceEntity::getName)
            .containsExactlyInAnyOrder(existing.name(), created.name());
    }

    @Test
    @DisplayName("When saving a resource, then the data is persisted")
    void testSaveAll_Persisted() {
        final Iterable<ResourceEntity> resources;
        final Resource                 resource;

        // GIVEN
        resource = Resources.data();

        // WHEN
        repository.saveAll(List.of(resource));

        // THEN
        resources = resourceSpringRepository.findAll();

        Assertions.assertThat(resources)
            .as("The resource is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(ResourceEntities.data());
    }

    @Test
    @DisplayName("When saving a resource, then the data is returned")
    void testSaveAll_Returned() {
        final Collection<Resource> created;
        final Resource             resource;

        // GIVEN
        resource = Resources.data();

        // WHEN
        created = repository.saveAll(List.of(resource));

        // THEN
        Assertions.assertThat(created)
            .as("The resource is returned")
            .singleElement()
            .isEqualTo(Resources.data());
    }

}

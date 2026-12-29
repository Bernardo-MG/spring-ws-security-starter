
package com.bernardomg.security.adapter.inbound.spring.initializer.loader;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import com.bernardomg.security.usecase.initializer.domain.model.PermissionConfig;
import com.bernardomg.security.usecase.initializer.domain.model.ResourcePermissionConfig;
import com.bernardomg.security.usecase.initializer.loader.PermissionConfigLoader;

@DisplayName("SpringResourcePermissionConfigLoader - load")
class TestSpringResourcePermissionConfigLoader {

    @TempDir
    private Path temporaryDirectory;

    private Resource createResource(final String filename, final String contents) throws IOException {

        final Path path;

        path = temporaryDirectory.resolve(filename);
        Files.writeString(path, contents);

        return new FileSystemResource(path);
    }

    @Test
    @DisplayName("When a permission configuration is available, then it is loaded")
    void testLoad() throws IOException {
        final Collection<PermissionConfig> result;
        final PermissionConfigLoader       loader;
        final Resource                     resource;
        final PermissionConfig             expected;
        final ResourcePermissionConfig     permission;

        // GIVEN
        resource = createResource("permissions.yml", """
                actions:
                  - create
                permissions:
                  - resource: data
                    actions:
                      - create
                """);
        loader = new SpringResourcePermissionConfigLoader(List.of(resource));

        permission = new ResourcePermissionConfig();
        permission.setResource("data");
        permission.setActions(List.of("create"));

        expected = new PermissionConfig();
        expected.setActions(List.of("create"));
        expected.setPermissions(List.of(permission));

        // WHEN
        result = loader.load();

        // THEN
        assertThat(result).as("The loaded permission configuration")
            .singleElement()
            .usingRecursiveComparison()
            .isEqualTo(expected);
    }

    @Test
    @DisplayName("When the resource is empty, then an empty configuration is produced")
    void testLoad_EmptyResource() throws IOException {
        final Collection<PermissionConfig> result;
        final PermissionConfigLoader       loader;
        final Resource                     resource;

        // GIVEN
        resource = createResource("empty.yml", "");
        loader = new SpringResourcePermissionConfigLoader(List.of(resource));

        // WHEN
        result = loader.load();

        // THEN
        assertThat(result).as("The loaded empty permission configuration")
            .singleElement()
            .usingRecursiveComparison()
            .isEqualTo(new PermissionConfig());
    }

    @Test
    @DisplayName("When the permissions resource is missing, then an exception is thrown")
    void testLoad_MissingResource() {
        final PermissionConfigLoader loader;
        final UncheckedIOException   exception;
        final Resource               resource;

        // GIVEN
        resource = new FileSystemResource(temporaryDirectory.resolve("missing.yml"));

        loader = new SpringResourcePermissionConfigLoader(List.of(resource));

        // WHEN
        exception = catchThrowableOfType(UncheckedIOException.class, loader::load);

        // THEN
        assertThat(exception).as("When the permissions resource is missing, then an exception is thrown (exception)")
            .isNotNull()
            .hasCauseInstanceOf(IOException.class)
            .hasRootCauseMessage("Missing permissions resource " + resource);
    }

    @Test
    @DisplayName("When multiple permission configuration resources are available, then all are loaded")
    void testLoad_MultipleResources() throws IOException {
        final List<PermissionConfig> result;
        final PermissionConfigLoader loader;
        final Resource               first;
        final Resource               second;

        // GIVEN
        first = createResource("first.yml", """
                actions:
                  - create
                permissions: []
                """);

        second = createResource("second.yml", """
                actions:
                  - read
                permissions: []
                """);

        loader = new SpringResourcePermissionConfigLoader(List.of(first, second));

        // WHEN
        result = loader.load()
            .stream()
            .toList();

        // THEN
        assertThat(result).as("The configurations contain the actions in resource order")
            .extracting(PermissionConfig::getActions)
            .containsExactly(List.of("create"), List.of("read"));
    }

    @Test
    @DisplayName("When no resources are available, then no configurations are produced")
    void testLoad_NoResources() {
        final Collection<PermissionConfig> result;
        final PermissionConfigLoader       loader;

        // GIVEN
        loader = new SpringResourcePermissionConfigLoader(List.of());

        // WHEN
        result = loader.load();

        // THEN
        assertThat(result).as("When no resources are available, then no configurations are produced (result)")
            .isEmpty();
    }

}

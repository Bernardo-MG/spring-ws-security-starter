
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.permission;

import java.util.Collection;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.permission.annotation.CreateAction;
import com.bernardomg.security.adapter.test.config.permission.factory.PermissionConstants;
import com.bernardomg.security.domain.permission.repository.ActionRepository;

@IntegrationTest
@DisplayName("JpaActionRepository - findAllNames")
class ITActionRepositoryFindAllNames {

    @Autowired
    private ActionRepository repository;

    @Test
    @DisplayName("When an action exists, then its name is returned")
    @CreateAction
    void testFindAllNames() {
        final Collection<String> names;

        // WHEN
        names = repository.findAllNames();

        // THEN
        Assertions.assertThat(names)
            .as("action names")
            .singleElement()
            .isEqualTo(PermissionConstants.CREATE);
    }

    @Test
    @DisplayName("When there is no data, then an empty list is returned")
    void testFindAllNames_NoData() {
        final Collection<String> names;

        // WHEN
        names = repository.findAllNames();

        // THEN
        Assertions.assertThat(names)
            .as("action names")
            .isEmpty();
    }

}

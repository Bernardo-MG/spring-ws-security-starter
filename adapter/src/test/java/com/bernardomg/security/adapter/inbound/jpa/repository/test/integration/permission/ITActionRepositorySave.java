
package com.bernardomg.security.adapter.inbound.jpa.repository.test.integration.permission;

import java.util.Collection;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.bernardomg.security.adapter.inbound.jpa.model.permission.ActionEntity;
import com.bernardomg.security.adapter.inbound.jpa.repository.permission.ActionSpringRepository;
import com.bernardomg.security.adapter.test.config.annotation.IntegrationTest;
import com.bernardomg.security.adapter.test.config.permission.annotation.CreateAction;
import com.bernardomg.security.adapter.test.config.permission.factory.ActionEntities;
import com.bernardomg.security.adapter.test.config.permission.factory.Actions;
import com.bernardomg.security.adapter.test.config.permission.factory.PermissionConstants;
import com.bernardomg.security.domain.permission.model.Action;
import com.bernardomg.security.domain.permission.repository.ActionRepository;

@IntegrationTest
@DisplayName("JpaActionRepository - saveAll")
class ITActionRepositorySave {

    @Autowired
    private ActionSpringRepository actionSpringRepository;

    @Autowired
    private ActionRepository       repository;

    @Test
    @DisplayName("When a new action is supplied twice, then it is persisted once")
    void testSaveAll_Duplicate_Persisted() {
        final Action action;

        // GIVEN
        action = Actions.create();

        // WHEN
        repository.saveAll(List.of(action, action));

        // THEN
        Assertions.assertThat(actionSpringRepository.findAll())
            .as("Only one action is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(ActionEntities.create());
    }

    @Test
    @DisplayName("When a new action is supplied twice, then it is returned once")
    void testSaveAll_Duplicate_Returned() {
        final Collection<Action> created;
        final Action             action;

        // GIVEN
        action = Actions.create();

        // WHEN
        created = repository.saveAll(List.of(action, action));

        // THEN
        Assertions.assertThat(created)
            .as("Only one action is returned")
            .singleElement()
            .isEqualTo(Actions.create());
    }

    @Test
    @DisplayName("When no data is saved, then nothing is persisted")
    void testSaveAll_Empty() {
        final Iterable<ActionEntity> actions;

        // WHEN
        repository.saveAll(List.of());

        // THEN
        actions = actionSpringRepository.findAll();

        Assertions.assertThat(actions)
            .as("No actions are persisted")
            .isEmpty();
    }

    @Test
    @DisplayName("When saving an existing action, then the data is persisted")
    @CreateAction
    void testSaveAll_Existing_Persisted() {
        final Iterable<ActionEntity> actions;
        final Action                 action;

        // GIVEN
        action = Actions.create();

        // WHEN
        repository.saveAll(List.of(action));

        // THEN
        actions = actionSpringRepository.findAll();

        Assertions.assertThat(actions)
            .as("The action is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(ActionEntities.create());
    }

    @Test
    @DisplayName("When saving an existing action, then its identity is preserved")
    @CreateAction
    void testSaveAll_Existing_RetainsIdentity() {
        final Action action;
        final Long   id;

        // GIVEN
        action = Actions.create();
        id = actionSpringRepository.findAll()
            .getFirst()
            .getId();

        // WHEN
        repository.saveAll(List.of(action));

        // THEN
        Assertions.assertThat(actionSpringRepository.findAll())
            .as("The original action identity is preserved")
            .singleElement()
            .extracting(ActionEntity::getId)
            .isEqualTo(id);
    }

    @Test
    @DisplayName("When saving an existing and a new action, then both are persisted")
    @CreateAction
    void testSaveAll_ExistingAndNew_Persisted() {
        final Action existing;
        final Action created;

        // GIVEN
        existing = Actions.create();
        created = new Action(PermissionConstants.READ);

        // WHEN
        repository.saveAll(List.of(existing, created));

        // THEN
        Assertions.assertThat(actionSpringRepository.findAll())
            .as("The existing and new action names are persisted")
            .extracting(ActionEntity::getName)
            .containsExactlyInAnyOrder(existing.name(), created.name());
    }

    @Test
    @DisplayName("When saving an action, then the data is persisted")
    void testSaveAll_Persisted() {
        final Iterable<ActionEntity> actions;
        final Action                 action;

        // GIVEN
        action = Actions.create();

        // WHEN
        repository.saveAll(List.of(action));

        // THEN
        actions = actionSpringRepository.findAll();

        Assertions.assertThat(actions)
            .as("The action is persisted")
            .singleElement()
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(ActionEntities.create());
    }

    @Test
    @DisplayName("When saving an action, then the data is returned")
    void testSaveAll_Returned() {
        final Collection<Action> created;
        final Action             action;

        // GIVEN
        action = Actions.create();

        // WHEN
        created = repository.saveAll(List.of(action));

        // THEN
        Assertions.assertThat(created)
            .as("The action is returned")
            .singleElement()
            .isEqualTo(Actions.create());
    }

}

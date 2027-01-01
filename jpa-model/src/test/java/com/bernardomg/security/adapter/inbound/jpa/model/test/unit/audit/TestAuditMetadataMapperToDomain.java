
package com.bernardomg.security.adapter.inbound.jpa.model.test.unit.audit;

import java.time.Instant;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadataMapper;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditUserEntity;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.security.domain.audit.model.AuditDetails.AuditUser;

@DisplayName("AuditMetadataMapper - toDomain")
class TestAuditMetadataMapperToDomain {

    private static final Instant   CREATED_AT = Instant.parse("2020-02-01T00:00:00Z");

    private static final AuditUser CREATOR    = new AuditUser("mail2@somewhere.com", "user2", "abc");

    private static final Instant   UPDATED_AT = Instant.parse("2021-02-01T00:00:00Z");

    private static final AuditUser UPDATER    = new AuditUser("mail@somewhere.com", "username", "name");

    @Test
    @DisplayName("When audit metadata contains timestamps and authors, then all audit details are returned")
    void testToDomain_Complete() {
        final AuditMetadata   metadata;
        final AuditUserEntity creator;
        final AuditUserEntity updater;
        final AuditDetails    details;

        // GIVEN
        creator = new AuditUserEntity();
        creator.setEmail(CREATOR.email());
        creator.setUsername(CREATOR.username());
        creator.setName(CREATOR.name());

        updater = new AuditUserEntity();
        updater.setEmail(UPDATER.email());
        updater.setUsername(UPDATER.username());
        updater.setName(UPDATER.name());

        metadata = new AuditMetadata();
        metadata.setCreatedAt(CREATED_AT);
        metadata.setCreatedBy(creator);
        metadata.setUpdatedAt(UPDATED_AT);
        metadata.setUpdatedBy(updater);

        // WHEN
        details = AuditMetadataMapper.toDomain(metadata);

        // THEN
        Assertions.assertThat(details)
            .as("Both timestamps and both authors are mapped")
            .isEqualTo(new AuditDetails(CREATED_AT, CREATOR, UPDATED_AT, UPDATER));
    }

    @Test
    @DisplayName("When audit metadata is empty, then empty audit details are returned")
    void testToDomain_Empty() {
        final AuditMetadata metadata;
        final AuditDetails  details;

        // GIVEN
        metadata = new AuditMetadata();

        // WHEN
        details = AuditMetadataMapper.toDomain(metadata);

        // THEN
        Assertions.assertThat(details)
            .as("The empty audit contains no timestamps or authors")
            .isEqualTo(new AuditDetails());
    }

    @Test
    @DisplayName("When audit metadata is missing, then empty audit details are returned")
    void testToDomain_Missing() {
        final AuditDetails details;

        // WHEN
        details = AuditMetadataMapper.toDomain(null);

        // THEN
        Assertions.assertThat(details)
            .as("The missing audit contains no timestamps or authors")
            .isEqualTo(new AuditDetails());
    }

}

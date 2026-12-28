
package com.bernardomg.security.adapter.inbound.jpa.repository.test.unit.audit;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditUserEntity;
import com.bernardomg.security.adapter.inbound.jpa.repository.audit.AuditMetadataMapper;
import com.bernardomg.security.adapter.test.config.audit.factory.Audits;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;
import com.bernardomg.security.domain.audit.model.AuditDetails;

@DisplayName("AuditMetadataMapper - toDomain")
class TestAuditMetadataMapperToDomain {

    @Test
    @DisplayName("When audit metadata contains timestamps and authors, then all audit details are returned")
    void testToDomain_Complete() {
        final AuditMetadata   metadata;
        final AuditUserEntity creator;
        final AuditUserEntity updater;
        final AuditDetails    details;

        // GIVEN
        creator = new AuditUserEntity();
        creator.setEmail(UserConstants.ALTERNATIVE_EMAIL);
        creator.setUsername(UserConstants.ALTERNATIVE_USERNAME);
        creator.setName(UserConstants.ALTERNATIVE_NAME);

        updater = new AuditUserEntity();
        updater.setEmail(UserConstants.EMAIL);
        updater.setUsername(UserConstants.USERNAME);
        updater.setName(UserConstants.NAME);

        metadata = new AuditMetadata();
        metadata.setCreatedAt(Audits.CREATED_AT);
        metadata.setCreatedBy(creator);
        metadata.setUpdatedAt(Audits.UPDATED_AT);
        metadata.setUpdatedBy(updater);

        // WHEN
        details = AuditMetadataMapper.toDomain(metadata);

        // THEN
        Assertions.assertThat(details)
            .as("Both timestamps and both authors are mapped")
            .isEqualTo(Audits.complete());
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

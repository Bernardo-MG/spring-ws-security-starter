
package com.bernardomg.security.adapter.outbound.rest.test.audit.model.unit;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.bernardomg.framework.audit.domain.model.AuditDetails;
import com.bernardomg.security.adapter.outbound.rest.audit.model.AuditDtoMapper;
import com.bernardomg.security.adapter.outbound.rest.user.dto.AuditDetailsDto;
import com.bernardomg.security.adapter.outbound.rest.user.dto.AuditUserDto;
import com.bernardomg.security.adapter.test.config.audit.factory.Audits;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;

@DisplayName("AuditDtoMapper - toDto")
class TestAuditDtoMapperToDto {

    @Test
    @DisplayName("When audit details contain timestamps and authors, then all audit information is mapped")
    void testToDto_Complete() {
        final AuditDetails    details;
        final AuditDetailsDto expected;
        final AuditDetailsDto dto;

        // GIVEN
        details = Audits.complete();
        expected = new AuditDetailsDto().createdAt(Audits.CREATED_AT)
            .createdBy(new AuditUserDto().email(UserConstants.ALTERNATIVE_EMAIL)
                .username(UserConstants.ALTERNATIVE_USERNAME)
                .name(UserConstants.ALTERNATIVE_NAME))
            .updatedAt(Audits.UPDATED_AT)
            .updatedBy(new AuditUserDto().email(UserConstants.EMAIL)
                .username(UserConstants.USERNAME)
                .name(UserConstants.NAME));

        // WHEN
        dto = AuditDtoMapper.toDto(details);

        // THEN
        Assertions.assertThat(dto)
            .as("Both timestamps and both authors are mapped")
            .isEqualTo(expected);
    }

    @Test
    @DisplayName("When audit details are empty, then an empty audit DTO is returned")
    void testToDto_Empty() {
        final AuditDetails    details;
        final AuditDetailsDto dto;

        // GIVEN
        details = new AuditDetails();

        // WHEN
        dto = AuditDtoMapper.toDto(details);

        // THEN
        Assertions.assertThat(dto)
            .as("The empty audit details are mapped")
            .isEqualTo(new AuditDetailsDto().createdAt(null)
                .createdBy(null)
                .updatedAt(null)
                .updatedBy(null));
    }

    @Test
    @DisplayName("When audit details are missing, then no audit DTO is returned")
    void testToDto_Missing() {
        final AuditDetailsDto dto;

        // WHEN
        dto = AuditDtoMapper.toDto(null);

        // THEN
        Assertions.assertThat(dto)
            .as("No audit DTO is returned for missing audit details")
            .isNull();
    }

}

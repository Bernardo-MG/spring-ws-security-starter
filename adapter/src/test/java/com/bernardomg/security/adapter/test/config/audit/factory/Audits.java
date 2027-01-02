
package com.bernardomg.security.adapter.test.config.audit.factory;

import java.time.Instant;

import com.bernardomg.framework.audit.domain.model.AuditDetails;
import com.bernardomg.framework.audit.domain.model.AuditDetails.AuditUser;
import com.bernardomg.security.adapter.test.config.user.factory.UserConstants;

public final class Audits {

    public static final Instant CREATED_AT = Instant.parse("2020-02-01T00:00:00Z");

    public static final Instant UPDATED_AT = Instant.parse("2021-02-01T00:00:00Z");

    public static final AuditDetails complete() {
        final AuditUser creator;
        final AuditUser updater;

        creator = new AuditUser(UserConstants.ALTERNATIVE_EMAIL, UserConstants.ALTERNATIVE_USERNAME,
            UserConstants.ALTERNATIVE_NAME);
        updater = new AuditUser(UserConstants.EMAIL, UserConstants.USERNAME, UserConstants.NAME);

        return new AuditDetails(CREATED_AT, creator, UPDATED_AT, updater);
    }

    private Audits() {
        super();
    }

}

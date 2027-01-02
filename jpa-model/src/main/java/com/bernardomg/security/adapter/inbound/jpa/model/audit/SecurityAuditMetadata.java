
package com.bernardomg.security.adapter.inbound.jpa.model.audit;

import com.bernardomg.framework.audit.jpa.model.AuditMetadata;

import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;

@Embeddable
public class SecurityAuditMetadata extends AuditMetadata {

    /**
     * Serialization id.
     */
    @Transient
    private static final long serialVersionUID = 6571072545115490466L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", referencedColumnName = "id", insertable = false, updatable = false)
    private AuditUserEntity   createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by", referencedColumnName = "id", insertable = false, updatable = false)
    private AuditUserEntity   updatedBy;

    public SecurityAuditMetadata() {
        super();
    }

    public AuditUserEntity getCreatedBy() {
        return createdBy;
    }

    public AuditUserEntity getUpdatedBy() {
        return updatedBy;
    }

    public void setCreatedBy(final AuditUserEntity createdBy) {
        this.createdBy = createdBy;
    }

    public void setUpdatedBy(final AuditUserEntity updatedBy) {
        this.updatedBy = updatedBy;
    }

}

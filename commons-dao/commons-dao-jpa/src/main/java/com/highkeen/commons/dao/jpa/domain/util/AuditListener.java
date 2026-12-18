package com.highkeen.commons.dao.jpa.domain.util;

import java.util.Optional;


import com.highkeen.commons.dao.domain.audit.HighkeenAuditor;
import com.highkeen.commons.dao.jpa.domain.AbstractBaseEntity;
import com.highkeen.commons.util.AuditUtil;
import com.highkeen.commons.util.DateUtil;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;



/**
 * Fills the audit columns of {@link AbstractBaseEntity} on insert and update. The user comes from
 * {@link HighkeenAuditor#current()}: {@code AuditUtil} (Axon event handlers, batch jobs), then the logged-in user,
 * then {@code "NA"}. The process name comes from {@code AuditUtil.getProcName()}, default {@code "Manual"}.
 * <p>
 * Registered on {@link AbstractBaseEntity} with {@code @EntityListeners}; it needs no Spring bean.
 *
 * @author SAMIK ROY
 */
public class AuditListener {

	/**
	 * Sets the last update.
	 *
	 * @param baseEntity
	 *            the new last update
	 */
	@SuppressWarnings("rawtypes")
	@PrePersist
	public void fireAtCreate(AbstractBaseEntity baseEntity) {
		long time = DateUtil.getUtcTime();
		baseEntity.setRowCreatedDate(time);
		baseEntity.setRowLastUpdatedDate(time);
		baseEntity.setRowLastModProcName(
				Optional.ofNullable(AuditUtil.getProcName())
				.orElse("Manual"));
		
		String auditor = HighkeenAuditor.current();
		baseEntity.setRowCreatedBy(auditor);
		baseEntity.setRowLastUpdatedBy(auditor);

	}
	
	
	@SuppressWarnings("rawtypes")
	@PreUpdate
	public void setLastUpdate(AbstractBaseEntity baseEntity) {
		long time = DateUtil.getUtcTime();
		baseEntity.setRowLastUpdatedDate(time);
		baseEntity.setRowLastModProcName(
				Optional.ofNullable(AuditUtil.getProcName())
				.orElse("Manual"));
		
		baseEntity.setRowLastUpdatedBy(HighkeenAuditor.current());

	}
	

}

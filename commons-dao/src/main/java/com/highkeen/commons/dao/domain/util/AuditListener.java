package com.highkeen.fettle.commons.dao.domain.util;

import java.util.Optional;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import org.springframework.stereotype.Component;

import com.highkeen.fettle.commons.dao.domain.AbstractBaseEntity;
import com.highkeen.fettle.commons.util.AuditUtil;
import com.highkeen.fettle.commons.util.DateUtil;

/**
 * The Class UserEntityLisner.
 *
 * @author SAMIK ROY
 */
@Component("adl")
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
		
		baseEntity.setRowCreatedBy(Optional.ofNullable(AuditUtil.getCurrentUserId()).orElse(""));
		baseEntity.setRowLastUpdatedBy(Optional.ofNullable(AuditUtil.getCurrentUserId()).orElse(""));

	}
	
	
	@SuppressWarnings("rawtypes")
	@PreUpdate
	public void setLastUpdate(AbstractBaseEntity baseEntity) {
		long time = DateUtil.getUtcTime();
		baseEntity.setRowLastUpdatedDate(time);
		baseEntity.setRowLastModProcName(
				Optional.ofNullable(AuditUtil.getProcName())
				.orElse("Manual"));
		
		baseEntity.setRowLastUpdatedBy(Optional.ofNullable(AuditUtil.getCurrentUserId()).orElse(""));

	}
	

}

package com.highkeen.commons.dao.jpa.domain.util;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.highkeen.commons.dao.jpa.domain.AbstractBaseEntity;
import com.highkeen.commons.util.AuditUtil;
import com.highkeen.commons.util.DateUtil;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;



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
		
		baseEntity.setRowCreatedBy(Optional.ofNullable(AuditUtil.getCurrentUserId()).orElse("NA"));
		baseEntity.setRowLastUpdatedBy(Optional.ofNullable(AuditUtil.getCurrentUserId()).orElse("NA"));

	}
	
	
	@SuppressWarnings("rawtypes")
	@PreUpdate
	public void setLastUpdate(AbstractBaseEntity baseEntity) {
		long time = DateUtil.getUtcTime();
		baseEntity.setRowLastUpdatedDate(time);
		baseEntity.setRowLastModProcName(
				Optional.ofNullable(AuditUtil.getProcName())
				.orElse("Manual"));
		
		baseEntity.setRowLastUpdatedBy(Optional.ofNullable(AuditUtil.getCurrentUserId()).orElse("NA"));

	}
	

}

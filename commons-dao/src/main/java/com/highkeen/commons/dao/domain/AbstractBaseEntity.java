package com.highkeen.fettle.commons.dao.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;

import com.highkeen.fettle.commons.dao.domain.util.AuditListener;

import lombok.Getter;
import lombok.Setter;

// TODO: Auto-generated Javadoc
/**
 * The Class AbstractBaseEntity.
 *
 * @param <PK>
 *            the generic type
 */
@EntityListeners(AuditListener.class)
@MappedSuperclass

/**
 * Gets the row version nbr.
 *
 * @return the row version nbr
 */

/**
 * Gets the row version nbr.
 *
 * @return the row version nbr
 */
@Getter

/**
 * Sets the row version nbr.
 *
 * @param rowVersionNbr the new row version nbr
 */

/**
 * Sets the row version nbr.
 *
 * @param rowVersionNbr the new row version nbr
 */
@Setter
public abstract class AbstractBaseEntity<PK> implements BaseEntity<PK> {

	

	/**  The STATUS. */
	@Column(name = "active", nullable = false)
	private Boolean active=Boolean.TRUE;

	/**  The ROW_CREATED_BY. */
	@Column(name = "created_by", nullable = false)
	private String rowCreatedBy;

	/**  The ROW_CREATED_DATE. */
	@Column(name = "created_date", nullable = false)
	private Long rowCreatedDate;

	/** The ROW_LAST_UPDATED_BY. */
	@Column(name = "updated_by")
	private String rowLastUpdatedBy;

	/** The ROW_LAST_UPDATED_DATE. */
	@Column(name = "updated_date")
	private Long rowLastUpdatedDate;

	/** The ROW_LAST_MOD_PROC_NAME. */
	@Column(name = "row_last_mod_proc_name", nullable = false, length = 200)
	private String rowLastModProcName;

	/** The ROW_VERSION_NBR. */
	@Version
	@Column(name = "row_version_nbr", nullable = false)
	private long rowVersionNbr;

	

	/**
	 * Hash code.
	 *
	 * @return the int
	 */
	/*
	 * (non-Javadoc)
	 * 
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((getKey() == null) ? 0 : getKey().hashCode());
		return result;
	}

	/**
	 * Equals.
	 *
	 * @param obj the obj
	 * @return true, if successful
	 */
	/*
	 * (non-Javadoc)
	 * 
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (!getClass().isAssignableFrom(obj.getClass()))
			return false;
		AbstractBaseEntity<?> other = (AbstractBaseEntity<?>) obj;
		if (getKey() == null) {
			if (other.getKey() != null)
				return false;
		} else if (!getKey().equals(other.getKey()))
			return false;
		return true;
	}
}

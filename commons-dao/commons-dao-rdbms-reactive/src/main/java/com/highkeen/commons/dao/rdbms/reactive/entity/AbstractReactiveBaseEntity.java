package com.highkeen.commons.dao.rdbms.reactive.entity;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;

import lombok.Getter;
import lombok.Setter;

// TODO: Auto-generated Javadoc
/**
 * The Class AbstractBaseEntity.
 *
 * @param <PK>
 *            the generic type
 */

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
public abstract class AbstractReactiveBaseEntity<PK> implements ReactiveBaseEntity<PK> {

	@Column(value = "active")
	private Boolean active=Boolean.TRUE;

	@CreatedBy
	@Column(value = "created_by")
	private String rowCreatedBy;

	@CreatedDate
	@Column(value = "created_date")
	private Long rowCreatedDate;

	
	@LastModifiedBy
	@Column(value = "updated_by")
	private String rowLastUpdatedBy;

	@LastModifiedDate

	@Column(value = "updated_date")
	private Long rowLastUpdatedDate;

	
	@Column(value = "row_last_mod_proc_name")
	private String rowLastModProcName;

	@Version
	@Column(value = "row_version_nbr")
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
		AbstractReactiveBaseEntity<?> other = (AbstractReactiveBaseEntity<?>) obj;
		if (getKey() == null) {
			if (other.getKey() != null)
				return false;
		} else if (!getKey().equals(other.getKey()))
			return false;
		return true;
	}
}

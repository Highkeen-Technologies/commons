package com.highkeen.commons.dao.elasticsearch.domain;


import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import jakarta.annotation.Nullable;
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
public abstract class AbstractBaseDocument<PK> implements BaseDocument<PK> {

	
	private Boolean active=Boolean.TRUE;

	@Nullable
	@CreatedBy
	private String rowCreatedBy;

	@Field(type = FieldType.Long)
	@CreatedDate
	@Nullable
	private Long rowCreatedDate;

	@Nullable
	@LastModifiedBy
	private String rowLastUpdatedBy;

	@Field(type = FieldType.Long)
	@LastModifiedDate
	@Nullable
	private Long rowLastUpdatedDate;

	@Field
	private String rowLastModProcName;


	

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
		AbstractBaseDocument<?> other = (AbstractBaseDocument<?>) obj;
		if (getKey() == null) {
			if (other.getKey() != null)
				return false;
		} else if (!getKey().equals(other.getKey()))
			return false;
		return true;
	}
}

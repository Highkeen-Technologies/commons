package com.highkeen.commons.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public interface IJdbcDatatypeSetter<T> {

	@SuppressWarnings("unchecked")
	default T convert(Object data) throws SQLException {
		return data !=null?(T) data : null;
	}

	default void convertAndSet(PreparedStatement ps, Object data, int parameterIndex) throws SQLException {
		setData(ps, convert(data), parameterIndex);
	}

	void setData(PreparedStatement ps, T data, int parameterIndex) throws SQLException;

}

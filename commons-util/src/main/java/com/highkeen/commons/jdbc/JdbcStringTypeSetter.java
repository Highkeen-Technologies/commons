package com.highkeen.commons.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcStringTypeSetter implements IJdbcDatatypeSetter<String> {

	@Override
	public void setData(PreparedStatement ps, String data, int parameterIndex) throws SQLException {
		ps.setString(parameterIndex, data);
	}
	
	@Override
	public String convert(Object data) throws SQLException {
		return data != null ? data.toString(): null;
	}

}

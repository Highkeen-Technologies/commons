package com.highkeen.commons.jdbc;

import java.sql.Clob;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcClobTypeSetter implements IJdbcDatatypeSetter<Clob> {

	@Override
	public void setData(PreparedStatement ps, Clob data, int parameterIndex) throws SQLException {
    ps.setClob(parameterIndex, data);		
	}

}

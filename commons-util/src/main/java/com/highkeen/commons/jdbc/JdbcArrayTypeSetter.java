package com.highkeen.commons.jdbc;

import java.sql.Array;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcArrayTypeSetter implements IJdbcDatatypeSetter<Array>{

	@Override
	public void setData(PreparedStatement ps, Array data, int parameterIndex) throws SQLException {
    ps.setArray(parameterIndex, data);		
	}

}

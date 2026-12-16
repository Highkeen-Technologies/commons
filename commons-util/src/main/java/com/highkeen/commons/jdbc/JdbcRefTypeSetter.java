package com.highkeen.commons.jdbc;

import java.sql.PreparedStatement;
import java.sql.Ref;
import java.sql.SQLException;

public class JdbcRefTypeSetter implements IJdbcDatatypeSetter<Ref> {

	@Override
	public void setData(PreparedStatement ps, Ref data, int parameterIndex) throws SQLException {
    ps.setRef(parameterIndex, data);		
	}

}

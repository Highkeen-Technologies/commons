package com.highkeen.commons.jdbc;

import java.sql.Blob;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcBlobTypeSetter implements IJdbcDatatypeSetter<Blob> {

	@Override
	public void setData(PreparedStatement ps, Blob data, int parameterIndex) throws SQLException {
    ps.setBlob(parameterIndex, data);		
	}

	
}
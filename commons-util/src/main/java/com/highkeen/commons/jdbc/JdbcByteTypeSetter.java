package com.highkeen.commons.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcByteTypeSetter implements IJdbcDatatypeSetter<Byte> {

	@Override
	public void setData(PreparedStatement ps, Byte data, int parameterIndex) throws SQLException {
        if(data==null) {
            ps.setNull(parameterIndex, java.sql.Types.BOOLEAN);
        } else {
            ps.setByte(parameterIndex, data);
        }
	}

}

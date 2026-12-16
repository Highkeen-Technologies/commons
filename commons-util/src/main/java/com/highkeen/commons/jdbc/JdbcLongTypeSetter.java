package com.highkeen.commons.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcLongTypeSetter implements IJdbcDatatypeSetter<Long> {

	@Override
	public void setData(PreparedStatement ps, Long data, int parameterIndex) throws SQLException {
        if(data==null) {
            ps.setNull(parameterIndex, java.sql.Types.BOOLEAN);
        } else {
            ps.setLong(parameterIndex, data);
        }
	}
	
	@Override
	public Long convert(Object data) throws SQLException {
        if(data == null) {
            return null;
        } else if(data instanceof Long)
			return (Long) data;
		else {
			return Double.valueOf(data.toString()).longValue();
		}
		
	}

}

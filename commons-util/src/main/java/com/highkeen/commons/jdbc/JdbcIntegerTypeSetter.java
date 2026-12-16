package com.highkeen.commons.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcIntegerTypeSetter implements IJdbcDatatypeSetter<Integer> {

	@Override
	public void setData(PreparedStatement ps, Integer data, int parameterIndex) throws SQLException {
	    if(data==null) {
	        ps.setNull(parameterIndex, java.sql.Types.INTEGER);
        } else {
            ps.setInt(parameterIndex, data);
        }
	}
	
	@Override
	public Integer convert(Object data) throws SQLException {
        if(data == null) {
            return null;
        } else if(data instanceof Integer)
			return (Integer) data;
		else {
			return Double.valueOf(data.toString()).intValue();
		}
	}

}

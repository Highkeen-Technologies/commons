package com.highkeen.commons.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

public class JdbcBooleanTypeSetter implements IJdbcDatatypeSetter<Boolean> {

	@Override
	public void setData(PreparedStatement ps, Boolean data, int parameterIndex) throws SQLException {
	    if(data==null) {
	        ps.setNull(parameterIndex, java.sql.Types.BOOLEAN);
        } else {
            ps.setBoolean(parameterIndex, data);
        }
	}
	
	@Override
	public Boolean convert(Object data) throws SQLException {
        if(data == null) {
            return null;
        } else if (data instanceof Boolean)
			return (Boolean) data;
		else if (data instanceof String) {
			return Boolean.valueOf(data.toString());
		} else {
			return Double.valueOf(data.toString())!=0.0;
		}
	}

}

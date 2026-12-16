package com.highkeen.commons.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcFloatTypeSetter implements IJdbcDatatypeSetter<Float> {

	@Override
	public void setData(PreparedStatement ps, Float data, int parameterIndex) throws SQLException {
        if(data==null) {
            ps.setNull(parameterIndex, java.sql.Types.BOOLEAN);
        } else {
            ps.setFloat(parameterIndex, data);
        }
	}
	
	@Override
	public Float convert(Object data) throws SQLException {
        if(data == null) {
            return null;
        } else if (data instanceof  Float) {
			return (Float) data;
		}
		else {
			return Float.valueOf(data.toString());
		}
	}

}

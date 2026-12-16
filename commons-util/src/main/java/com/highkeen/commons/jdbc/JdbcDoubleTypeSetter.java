package com.highkeen.commons.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcDoubleTypeSetter implements IJdbcDatatypeSetter<Double> {

	@Override
	public void setData(PreparedStatement ps, Double data, int parameterIndex) throws SQLException {
        if(data==null) {
            ps.setNull(parameterIndex, java.sql.Types.BOOLEAN);
        } else {
            ps.setDouble(parameterIndex, data);
        }
	}
	
	@Override
	public Double convert(Object data) throws SQLException {
        if(data == null) {
            return null;
        } else if (data instanceof Double) {
			return (Double) data;
		}
		else  {
			return Double.valueOf(data.toString());
		}
	}

}

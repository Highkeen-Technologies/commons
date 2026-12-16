package com.highkeen.commons.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcShortTypeSetter implements IJdbcDatatypeSetter<Short> {

	@Override
	public void setData(PreparedStatement ps, Short data, int parameterIndex) throws SQLException {
        if(data==null) {
            ps.setNull(parameterIndex, java.sql.Types.BOOLEAN);
        } else {
            ps.setShort(parameterIndex, data);
        }
	}
	
	@Override
	public Short convert(Object data) throws SQLException {
        if(data == null) {
            return null;
        } else if(data instanceof Short)
			return (Short) data;
		else if (data instanceof Long){
			return ((Long) data).shortValue();
		}
		else if (data instanceof Integer){
			return ((Integer) data).shortValue();
		}
        else {
            return Double.valueOf(data.toString()).shortValue();
        }
	}

}

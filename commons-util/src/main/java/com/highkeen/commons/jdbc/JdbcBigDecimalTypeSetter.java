package com.highkeen.commons.jdbc;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcBigDecimalTypeSetter implements IJdbcDatatypeSetter<BigDecimal> {

	@Override
	public void setData(PreparedStatement ps, BigDecimal data, int parameterIndex) throws SQLException {
		ps.setBigDecimal(parameterIndex, data);
	}

	@Override
	public BigDecimal convert(Object data) throws SQLException {
	    if(data == null) {
	        return null;
        } else if (data instanceof BigDecimal)
			return (BigDecimal) data;
		else if (data instanceof Double) {
			return BigDecimal.valueOf((double)data);
		} else if (data instanceof Float) {
			return BigDecimal.valueOf((float)data);
		} else {
			return new BigDecimal(data.toString());
		}
	}

}

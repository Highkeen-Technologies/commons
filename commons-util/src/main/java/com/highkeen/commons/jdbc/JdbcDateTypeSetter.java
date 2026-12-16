package com.highkeen.commons.jdbc;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcDateTypeSetter implements IJdbcDatatypeSetter<Date> {

	@Override
	public void setData(PreparedStatement ps, Date data, int parameterIndex) throws SQLException {
		ps.setDate(parameterIndex, data);
	}

	@Override
	public Date convert(Object data) throws SQLException {
        if(data == null) {
            return null;
        } else if (data instanceof Date) {
			return (Date) data;
		}
		else if (data instanceof java.util.Date) {
			return new java.sql.Date(((java.util.Date)data).getTime());
		}
		else if (data instanceof String) {
			return Date.valueOf(data.toString());
		}
		else {
			return new Date(Long.valueOf(data.toString()));
		}
	}

}

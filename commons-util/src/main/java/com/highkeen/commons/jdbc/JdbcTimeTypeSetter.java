package com.highkeen.commons.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;

public class JdbcTimeTypeSetter implements IJdbcDatatypeSetter<Time> {

	@Override
	public void setData(PreparedStatement ps, Time data, int parameterIndex) throws SQLException {
		ps.setTime(parameterIndex, data);
	}
	
	@Override
	public Time convert(Object data) throws SQLException {
        if(data == null) {
            return null;
        } else if (data instanceof Time)
			return (Time) data;
		else if (data instanceof Long) {
			return new Time((Long)data);
		} else if (data instanceof Integer) {
			return new Time((Integer)data);
		} else if (data instanceof Double) {
            return new Time(((Double)data).longValue());
        } else if (data instanceof Float) {
            return new Time(((Float)data).intValue());
        } else  {
            return Time.valueOf(data.toString());
        }
	}

}

package com.highkeen.commons.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class JdbcTimestampTypeSetter implements IJdbcDatatypeSetter<Timestamp> {

    @Override
    public void setData(PreparedStatement ps, Timestamp data, int parameterIndex) throws SQLException {
        ps.setTimestamp(parameterIndex, data);
    }

    @Override
    public Timestamp convert(Object data) throws SQLException {
        if(data == null) {
            return null;
        } else if (data instanceof Timestamp)
            return (Timestamp) data;
         else if (data instanceof Long) {
            return new Timestamp((Long) data);
        } else if (data instanceof Integer) {
            return new Timestamp((Integer) data);
        } else if (data instanceof Double) {
            return new Timestamp(((Double) data).longValue());
        } else if (data instanceof Float) {
            return new Timestamp(((Float) data).intValue());
        }
        else if (data instanceof Date) {
            return new Timestamp(((Date)data).getTime());
        }
        else {
            try {
                return Timestamp.valueOf(data.toString());
            } catch (IllegalArgumentException e) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
                try {
                    return new Timestamp(sdf.parse(data.toString()).getTime());
                } catch (ParseException e1) {
                    throw new IllegalStateException(e);
                }
            }
        }
    }

}

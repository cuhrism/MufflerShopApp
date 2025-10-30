package app.mufflershopapp.db;

import java.sql.*;
import java.util.*;

public abstract class BaseDao<T> {

    protected abstract T map(ResultSet rs) throws SQLException;

    protected List<T> queryList(String sql, Object... params) throws SQLException {
        Connection c = DataSource.get();                         // DO NOT close
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            setParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    protected Optional<T> queryOne(String sql, Object... params) throws SQLException {
        Connection c = DataSource.get();                         // DO NOT close
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            setParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    protected int execute(String sql, Object... params) throws SQLException {
        Connection c = DataSource.get();                         // DO NOT close
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            setParams(ps, params);
            return ps.executeUpdate();
        }
    }

    protected int executeReturningRowId(String insertSql, Object... params) throws SQLException {
        Connection c = DataSource.get();                         // DO NOT close
        try (PreparedStatement ps = c.prepareStatement(insertSql)) {
            setParams(ps, params);
            ps.executeUpdate();
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void setParams(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
    }
}

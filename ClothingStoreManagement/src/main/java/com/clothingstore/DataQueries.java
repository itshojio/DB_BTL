package com.clothingstore;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Shared read-only query helper for background refresh workers. */
final class DataQueries {
    private DataQueries() { }

    static List<Object[]> read(Connection conn, String sql) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            int count = rs.getMetaData().getColumnCount();
            List<Object[]> rows = new ArrayList<>();
            while (rs.next()) {
                Object[] row = new Object[count];
                for (int i = 0; i < count; i++) row[i] = rs.getObject(i + 1);
                rows.add(row);
            }
            return rows;
        }
    }
}

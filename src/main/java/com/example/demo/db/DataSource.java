// app/mufflershopapp/db/DataSource.java
package com.example.demo.db;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.*;

public final class DataSource {
    private static String URL = "jdbc:sqlite:mufflershop.db";  // file in project working dir
    private static Connection single;

    private DataSource() {}

    /** Call this early to override the JDBC URL (e.g., "jdbc:sqlite::memory:" for tests). */
    public static synchronized void setUrl(String jdbcUrl) {
        URL = jdbcUrl;
        closeQuietly(single);
        single = null;
    }

    public static synchronized Connection get() throws SQLException {
        try { Class.forName("org.sqlite.JDBC"); } catch (ClassNotFoundException ignored) {}
        if (single == null || single.isClosed()) {
            single = DriverManager.getConnection(URL);
            try (Statement st = single.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
        }
        return single;
    }


    /** Runs a SQL resource from classpath (e.g., "db/schema.sql"). */
    public static void runSqlResource(String resourcePath) throws Exception {
        var url = DataSource.class.getResource(resourcePath);
        System.out.println(url);
        if (url == null) throw new IllegalArgumentException("Resource not found: " + resourcePath);

        try (var in = url.openStream();
             var reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
             Connection conn = DriverManager.getConnection(URL);  // temp connection
             Statement stmt = conn.createStatement()) {

            stmt.execute("PRAGMA foreign_keys = ON");

            var sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                String t = line.trim();
                if (t.isEmpty() || t.startsWith("--")) continue;
                sb.append(line).append('\n');
            }
            for (String sql : sb.toString().split(";")) {
                sql = sql.trim();
                if (!sql.isEmpty()) stmt.execute(sql);
            }
        }
    }



    private static void closeQuietly(AutoCloseable c) {
        if (c != null) try { c.close(); } catch (Exception ignore) {}
    }
}

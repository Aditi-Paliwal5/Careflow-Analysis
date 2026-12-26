package com.careflow.db;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;

public class Database {
    private final String url;

    public Database() {
        this("jdbc:h2:mem:careflow;MODE=Oracle;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1");
    }

    public Database(String url) {
        this.url = url;
    }

    public Connection connection() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    public void initialize() {
        try {
            Class.forName("org.h2.Driver");
            try (Connection c = connection()) {
                runScript(c, "/database/h2/schema.sql");
                runScript(c, "/database/h2/data.sql");
            }
        } catch (Exception e) {
            throw new IllegalStateException("Unable to initialize H2 clinical database", e);
        }
    }

    private void runScript(Connection c, String resource) throws Exception {
        String sql;
        try (InputStream in = Database.class.getResourceAsStream(resource)) {
            if (in == null) throw new FileNotFoundException(resource);
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        StringBuilder st = new StringBuilder();
        boolean inString = false;
        for (int i = 0; i < sql.length(); i++) {
            char ch = sql.charAt(i);
            if (ch == '\'') inString = !inString;
            if (ch == ';' && !inString) {
                execute(c, st.toString());
                st.setLength(0);
            } else st.append(ch);
        }
        execute(c, st.toString());
    }

    private void execute(Connection c, String sql) throws SQLException {
        String t = sql.strip();
        if (t.isEmpty()) return;
        if (t.startsWith("--")) {
            int nl = t.indexOf('\n');
            if (nl < 0) return;
            t = t.substring(nl).strip();
            if (t.isEmpty()) return;
        }
        try (Statement s = c.createStatement()) {
            s.execute(t);
        }
    }
}

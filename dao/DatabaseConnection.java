package com.payroll.dao;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseConnection {
  private static Connection connection;

  public static Connection getConnection() throws SQLException {
    if (connection == null || connection.isClosed()) {
      String dbType = System.getProperty("db.type", "h2");

      if ("mysql".equalsIgnoreCase(dbType)) {
        String url = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/payroll_db?useSSL=false&allowPublicKeyRetrieval=true");
        String user = System.getProperty("db.user", "root");
        String password = System.getProperty("db.password", "");
        connection = DriverManager.getConnection(url, user, password);
      } else {
        String url = "jdbc:h2:./data/payroll_db;AUTO_SERVER=TRUE;MODE=MySQL";
        connection = DriverManager.getConnection(url, "sa", "");
      }
    }
    return connection;
  }

  public static void initializeSchema() throws Exception {
    String sql = loadSchemaSql();
    try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
      for (String statement : sql.split(";")) {
        String trimmed = statement.trim();
        if (!trimmed.isEmpty()) {
          stmt.execute(trimmed);
        }
      }
    }
  }

  private static String loadSchemaSql() throws Exception {
    Path external = Path.of("sql", "schema.sql");
    if (Files.exists(external)) {
      return Files.readString(external);
    }

    try (InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream("schema.sql")) {
      if (in != null) {
        return new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))
            .lines()
            .collect(Collectors.joining("\n"));
      }
    }
    throw new IllegalStateException("schema.sql not found");
  }

  public static void close() {
    if (connection != null) {
      try {
        connection.close();
      } catch (SQLException ignored) {
      }
      connection = null;
    }
  }
}

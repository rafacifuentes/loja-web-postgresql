package br.edu.ifto.web.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Cria conexões JDBC com PostgreSQL. Uma conexão nova é aberta por operação DAO. */
public final class ConnectionFactory {
    private ConnectionFactory() { }

    public static Connection getConnection() throws SQLException {
        String url = env("DB_URL", "jdbc:postgresql://localhost:5432/loja_web");
        String user = env("DB_USER", "loja_user");
        String password = env("DB_PASSWORD", "loja_pass");
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver JDBC do PostgreSQL não encontrado.", e);
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}

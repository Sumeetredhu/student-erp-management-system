package com.example.data;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class DbHelpingService {

    private static HikariDataSource authDataSource;
    private static HikariDataSource erpDataSource;

    static {
        try {
            String host = DbConfig.get("db.host", "localhost");
            String port = DbConfig.get("db.port", "3306");
            String user = DbConfig.get("db.user", "root");
            String password = DbConfig.get("db.password", "");

            HikariConfig authConfig = new HikariConfig();
            authConfig.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/Auth?useSSL=false&serverTimezone=UTC");
            authConfig.setUsername(user);
            authConfig.setPassword(password);
            authConfig.setDriverClassName("com.mysql.cj.jdbc.Driver");
            authConfig.addDataSourceProperty("cachePrepStmts", "true");
            authConfig.addDataSourceProperty("prepStmtCacheSize", "250");
            authConfig.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            authDataSource = new HikariDataSource(authConfig);

            HikariConfig erpConfig = new HikariConfig();
            erpConfig.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/Student?useSSL=false&serverTimezone=UTC");
            erpConfig.setUsername(user);
            erpConfig.setPassword(password);
            erpConfig.setDriverClassName("com.mysql.cj.jdbc.Driver");
            erpConfig.addDataSourceProperty("cachePrepStmts", "true");
            erpConfig.addDataSourceProperty("prepStmtCacheSize", "250");
            erpConfig.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            erpDataSource = new HikariDataSource(erpConfig);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize database connections!", e);
        }
    }

    /**
     * Gets a connection to the Auth database .
     */
    public static Connection getAuthConnection() throws SQLException {
        return authDataSource.getConnection();
    }

    /**
     * Gets a connection to the ERP database (students, courses, etc.).
     */
    public static Connection getErpConnection() throws SQLException {
        return erpDataSource.getConnection();
    }
}
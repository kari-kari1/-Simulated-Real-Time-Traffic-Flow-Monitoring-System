package org.example;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static HikariDataSource dataSource;

    public static void initialize(String jdbcUrl, String username, String password) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);

        dataSource = new HikariDataSource(config);
        ensureSchema();
        System.out.println("Database connection pool initialized: " + jdbcUrl);
    }

    public static boolean insertCarData(CarData carData) {
        String sql = "INSERT INTO car (car_id, longitude, latitude, speed, type) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, carData.getCarId());
            pstmt.setDouble(2, carData.getLongitude());
            pstmt.setDouble(3, carData.getLatitude());
            pstmt.setDouble(4, carData.getSpeed());
            pstmt.setString(5, carData.getType());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private static void ensureSchema() {
        String sql = """
                CREATE TABLE IF NOT EXISTS car (
                    id BIGINT NOT NULL AUTO_INCREMENT,
                    car_id VARCHAR(20) NOT NULL,
                    longitude DECIMAL(11, 6) NOT NULL,
                    latitude DECIMAL(10, 6) NOT NULL,
                    speed DECIMAL(6, 2) NOT NULL,
                    type VARCHAR(20) NOT NULL,
                    timestamp TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
                    PRIMARY KEY (id),
                    INDEX idx_car_latest (car_id, id),
                    INDEX idx_car_time (timestamp),
                    INDEX idx_car_type (type)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                """;

        try (Connection conn = dataSource.getConnection();
             Statement statement = conn.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize database schema", e);
        }
    }

    public static void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("Database connection pool closed");
        }
    }
}

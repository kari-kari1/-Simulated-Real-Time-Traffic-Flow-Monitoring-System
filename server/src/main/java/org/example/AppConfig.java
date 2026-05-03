package org.example;

public final class AppConfig {
    private static final String DEFAULT_DB_URL =
            "jdbc:mysql://127.0.0.1:3306/car_data"
                    + "?useSSL=false"
                    + "&serverTimezone=Asia/Shanghai"
                    + "&allowPublicKeyRetrieval=true"
                    + "&createDatabaseIfNotExist=true"
                    + "&useUnicode=true"
                    + "&characterEncoding=utf8";

    private AppConfig() {
    }

    public static String dbUrl() {
        return value("traffic.db.url", "TRAFFIC_DB_URL", DEFAULT_DB_URL);
    }

    public static String dbUser() {
        // TODO: 复现时请修改为你的数据库用户名
        return value("traffic.db.user", "TRAFFIC_DB_USER", "YOUR_DB_USER");
    }

    public static String dbPassword() {
        // TODO: 复现时请修改为你的数据库密码
        return value("traffic.db.password", "TRAFFIC_DB_PASSWORD", "YOUR_DB_PASSWORD");
    }

    public static int serverPort() {
        return intValue("traffic.server.port", "TRAFFIC_SERVER_PORT", 8090);
    }

    private static String value(String propertyName, String envName, String defaultValue) {
        String propertyValue = System.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }
        String envValue = System.getenv(envName);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
        return defaultValue;
    }

    private static int intValue(String propertyName, String envName, int defaultValue) {
        String value = value(propertyName, envName, Integer.toString(defaultValue));
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }
}
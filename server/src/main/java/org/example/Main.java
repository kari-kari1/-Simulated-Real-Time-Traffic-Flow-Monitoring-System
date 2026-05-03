package org.example;

public class Main {
    public static void main(String[] args) {
        try {
            AppServer server = new AppServer(
                    AppConfig.serverPort(),
                    AppConfig.dbUrl(),
                    AppConfig.dbUser(),
                    AppConfig.dbPassword()
            );
            server.run();
        } catch (Exception e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

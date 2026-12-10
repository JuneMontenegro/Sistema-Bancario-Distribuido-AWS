package com.banco.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class DatabaseConnection {

    private static final Map<String, String> CONFIG = loadConfig();

    private static Map<String, String> loadConfig() {
        Map<String, String> values = new HashMap<>();
        Path envFile = Path.of(".env");

        try {
            for (String line : Files.readAllLines(envFile)) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("=", 2);

                if (parts.length == 2) {
                    String value = parts[1].trim();

                    if ((value.startsWith("'") && value.endsWith("'"))
                            || (value.startsWith("\"") && value.endsWith("\""))) {
                        value = value.substring(1, value.length() - 1);
                    }

                    values.put(parts[0].trim(), value);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                "No fue posible leer el archivo .env", e
            );
        }

        return values;
    }

    public static Connection getConnection() throws SQLException {
        String host = required("DB_HOST");
        String port = required("DB_PORT");
        String database = required("DB_NAME");
        String user = required("DB_USER");
        String password = required("DB_PASSWORD");

        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?serverTimezone=UTC";

        return DriverManager.getConnection(url, user, password);
    }

    private static String required(String key) {
        String value = CONFIG.get(key);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                "Falta configurar la variable " + key + " en .env"
            );
        }

        return value;
    }
}

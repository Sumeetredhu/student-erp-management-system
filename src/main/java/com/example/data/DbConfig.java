package com.example.data;

import java.io.InputStream;
import java.util.Properties;

final class DbConfig {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = DbConfig.class.getResourceAsStream("/db.properties")) {
            if (is == null) {
                throw new RuntimeException(
                        "Missing src/main/resources/db.properties. Copy db.properties.example to " +
                        "db.properties and fill in your local MySQL credentials.");
            }
            PROPS.load(is);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load db.properties", e);
        }
    }

    private DbConfig() {
    }

    static String get(String key, String defaultValue) {
        return PROPS.getProperty(key, defaultValue);
    }
}

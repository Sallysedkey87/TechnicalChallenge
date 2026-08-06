package com.orangehrm.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader — single source of truth for configuration.
 * Priority chain (highest wins): system property -> environment variable
 * -> properties file. Loads once from the classpath in a static block.
 */
public final class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final Properties props = new Properties();

    static {
        try (InputStream in = ConfigReader.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on classpath");
            }
            props.load(in);
            log.info("config.properties loaded ({} keys)", props.size());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }
    }

    private ConfigReader() {}

    public static String get(String key) {
        String value = System.getProperty(key);
        if (value != null && !value.isBlank()) return value;

        String envKey = key.toUpperCase().replace(".", "_");
        value = System.getenv(envKey);
        if (value != null && !value.isBlank()) return value;

        value = props.getProperty(key);
        if (value != null && !value.isBlank()) return value;

        throw new IllegalArgumentException(
            "Config key '" + key + "' not found in system properties, "
            + "environment variables, or config.properties.");
    }

    public static String getBrowser() {
        return get("browser");
    }

    public static String getBaseUrl() {
        return get("base.url");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless"));
    }

    public static int getExplicitTimeout() {
        return Integer.parseInt(get("timeout.explicit"));
    }

    public static boolean isScreenshotOnFailure() {
        return Boolean.parseBoolean(get("screenshot.on.failure"));
    }
}
